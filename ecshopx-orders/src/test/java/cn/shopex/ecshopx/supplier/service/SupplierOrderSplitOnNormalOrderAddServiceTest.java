package cn.shopex.ecshopx.supplier.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersRelSupplierMapper;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleListStatusSupport;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SupplierOrderSplitOnNormalOrderAddServiceTest {

	private static final long COMPANY_ID = 38L;
	private static final long ORDER_ID = 5462577000133850L;

	@Mock NormalOrdersMapper orderMapper;
	@Mock NormalOrdersItemsMapper itemsMapper;
	@Mock NormalOrdersRelSupplierMapper relMapper;
	@Mock SupplierOrderMapper supplierOrderMapper;

	private SupplierOrderSplitOnNormalOrderAddService service;
	private NormalOrders parent;

	@BeforeEach
	void setUp() {
		service = new SupplierOrderSplitOnNormalOrderAddService(
				orderMapper, itemsMapper, relMapper, supplierOrderMapper);
		parent = new NormalOrders();
		parent.setCompanyId(COMPANY_ID);
		parent.setOrderId(ORDER_ID);
		parent.setUserId(3850L);
		parent.setIsPresale(true);
		parent.setOrderStatus("NOTPAY");
		parent.setPayStatus("ADVANCE_PAY");
		NormalOrdersItems item = new NormalOrdersItems();
		item.setSupplierId(246);
		when(orderMapper.selectOne(any())).thenReturn(parent);
		when(itemsMapper.selectList(any())).thenReturn(List.of(item));
		when(relMapper.selectList(any())).thenReturn(List.of());
	}

	@Test
	void zeroCashDepositCreatesSupplierOrderWaitingForTail() {
		SupplierOrder child = splitAndCapture();

		assertThat(child.getOrderStatus()).isEqualTo("NOTPAY");
		assertThat(child.getPayStatus()).isEqualTo("ADVANCE_PAY");
		Map<String, Object> row = new HashMap<>();
		row.put("is_presale", true);
		row.put("presale_type", "deposit");
		row.put("order_status", child.getOrderStatus());
		row.put("pay_status", child.getPayStatus());
		assertThat(OrderPresaleListStatusSupport.tryResolvePaymentPhaseMessage(row)).isEqualTo("待付尾款");
		assertThat(row.get("order_status_des")).isEqualTo("PRESALE_WAIT_TAIL");
	}

	@Test
	void fullyCoveredPresaleCreatesPaidSupplierOrder() {
		parent.setOrderStatus("PAYED");
		parent.setPayStatus("PAYED");

		SupplierOrder child = splitAndCapture();

		assertThat(child.getOrderStatus()).isEqualTo("PAYED");
		assertThat(child.getPayStatus()).isEqualTo("PAYED");
	}

	@Test
	void presaleInTailWindowKeepsPaymentStage() {
		parent.setPayStatus("TAIL_PAY");

		assertThat(splitAndCapture().getPayStatus()).isEqualTo("TAIL_PAY");
	}

	@Test
	void unpaidPresaleCreatesUnpaidSupplierOrder() {
		parent.setPayStatus("NOTPAY");

		assertThat(splitAndCapture().getPayStatus()).isEqualTo("NOTPAY");
	}

	@Test
	void normalOrderKeepsInitialUnpaidState() {
		parent.setIsPresale(false);
		parent.setOrderStatus("PAYED");
		parent.setPayStatus("PAYED");

		SupplierOrder child = splitAndCapture();

		assertThat(child.getOrderStatus()).isEqualTo("NOTPAY");
		assertThat(child.getPayStatus()).isEqualTo("NOTPAY");
	}

	@Test
	void repeatedSplitDoesNotRecreateSupplierOrder() {
		when(supplierOrderMapper.selectCount(any())).thenReturn(1L);

		service.split(COMPANY_ID, ORDER_ID);

		verify(supplierOrderMapper, never()).insert(any(SupplierOrder.class));
	}

	private SupplierOrder splitAndCapture() {
		service.split(COMPANY_ID, ORDER_ID);
		ArgumentCaptor<SupplierOrder> captor = ArgumentCaptor.forClass(SupplierOrder.class);
		verify(supplierOrderMapper).insert(captor.capture());
		return captor.getValue();
	}
}
