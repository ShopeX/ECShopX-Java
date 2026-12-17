package cn.shopex.ecshopx.orders.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderPresaleAdminRefundDepositServiceTest {

	@Mock NormalOrdersMapper normalOrdersMapper;
	@Mock OrderPresalePaymentNodeMapper nodeMapper;
	@Mock OrdersPresaleRefundExecutor refundExecutor;
	@Mock SupplierOrderMapper supplierOrderMapper;

	OrderPresaleAdminRefundDepositService service;

	@BeforeEach
	void setUp() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, OrderPresalePaymentNode.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
		TableInfoHelper.initTableInfo(assistant, SupplierOrder.class);
		service = new OrderPresaleAdminRefundDepositService(
				normalOrdersMapper, nodeMapper, refundExecutor, supplierOrderMapper);
	}

	@Test
	@DisplayName("免审补退：带操作者调用 execute 并返回 PROCESSING")
	void refundDepositAutoApprove() {
		NormalOrders order = new NormalOrders();
		order.setIsPresale(true);
		order.setOrderStatus("CANCEL");
		order.setCompanyId(10L);
		order.setOrderId(20L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		OrderPresalePaymentNode deposit = new OrderPresalePaymentNode();
		deposit.setId(1L);
		deposit.setNodeType("deposit");
		deposit.setPayStatus("PAYED");
		deposit.setRefundStatus("NONE");
		deposit.setAmount(6000);
		deposit.setPointUse(3);
		deposit.setPointFee(300);
		deposit.setDepositFee(0);
		when(nodeMapper.selectOne(any())).thenReturn(deposit);
		when(refundExecutor.execute(anyLong(), anyLong(), any(), anyString(), anyString(), anyLong()))
				.thenReturn(888L);

		Map<String, Object> out = service.refundDeposit(10L, 20L, "admin", 99L);

		assertThat(out.get("aftersales_bn")).isEqualTo(888L);
		assertThat(out.get("refund_fee")).isEqualTo(5700);
		assertThat(out.get("refund_status")).isEqualTo("PROCESSING");

		ArgumentCaptor<OrderPresaleRefundPolicy.Decision> decisionCaptor =
				ArgumentCaptor.forClass(OrderPresaleRefundPolicy.Decision.class);
		verify(refundExecutor)
				.execute(eq(10L), eq(20L), decisionCaptor.capture(), eq("后管补退定金"), eq("admin"), eq(99L));
		assertThat(decisionCaptor.getValue().refundDeposit()).isTrue();
	}

	@ParameterizedTest
	@ValueSource(strings = {"admin", "distributor", "merchant"})
	void nonSupplierCannotRefundSupplierOrder(String operatorType) {
		NormalOrders order = order("supplier");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		assertThatThrownBy(() -> service.refundDeposit(10L, 20L, operatorType, 99L))
				.isInstanceOf(ForbiddenException.class);
		verifyNoInteractions(nodeMapper, refundExecutor);
	}

	@Test
	void supplierCannotRefundPlatformOrder() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(order("self"));
		assertThatThrownBy(() -> service.refundDeposit(10L, 20L, "supplier", 246L))
				.isInstanceOf(ForbiddenException.class);
		verifyNoInteractions(nodeMapper, refundExecutor);
	}

	@Test
	void supplierCannotRefundForeignOrder() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(order("supplier"));
		when(supplierOrderMapper.selectOne(any())).thenReturn(null);
		assertThatThrownBy(() -> service.refundDeposit(10L, 20L, "supplier", 246L))
				.isInstanceOf(ForbiddenException.class);
		verifyNoInteractions(nodeMapper, refundExecutor);
	}

	@Test
	void supplierCanRefundOwnOrderWithZeroMainSupplierId() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(order("supplier"));
		SupplierOrder supplier = new SupplierOrder();
		supplier.setCompanyId(10L);
		supplier.setOrderId(20L);
		supplier.setSupplierId(246);
		when(supplierOrderMapper.selectOne(any())).thenReturn(supplier);
		OrderPresalePaymentNode deposit = new OrderPresalePaymentNode();
		deposit.setPayStatus("PAYED");
		deposit.setRefundStatus("NONE");
		deposit.setAmount(13);
		deposit.setPointUse(13);
		deposit.setPointFee(13);
		when(nodeMapper.selectOne(any())).thenReturn(deposit);
		when(refundExecutor.execute(anyLong(), anyLong(), any(), anyString(), anyString(), anyLong()))
				.thenReturn(888L);

		Map<String, Object> result = service.refundDeposit(10L, 20L, "supplier", 246L);

		assertThat(result.get("aftersales_bn")).isEqualTo(888L);
		assertThat(result.get("refund_point")).isEqualTo(13);
		verify(refundExecutor).execute(eq(10L), eq(20L), any(), eq("后管补退定金"), eq("supplier"), eq(246L));
	}

	private NormalOrders order(String holder) {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(10L);
		order.setOrderId(20L);
		order.setOrderHolder(holder);
		order.setSupplierId(0);
		order.setIsPresale(true);
		order.setOrderStatus("CANCEL");
		return order;
	}

	@Test
	@DisplayName("PROCESSING 中重复补退抛错")
	void processingBlocks() {
		NormalOrders order = new NormalOrders();
		order.setIsPresale(true);
		order.setOrderStatus("CANCEL");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		OrderPresalePaymentNode deposit = new OrderPresalePaymentNode();
		deposit.setPayStatus("PAYED");
		deposit.setRefundStatus("PROCESSING");
		when(nodeMapper.selectOne(any())).thenReturn(deposit);

		assertThatThrownBy(() -> service.refundDeposit(10L, 20L, "admin", 1L))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("不可退定金");
	}
}
