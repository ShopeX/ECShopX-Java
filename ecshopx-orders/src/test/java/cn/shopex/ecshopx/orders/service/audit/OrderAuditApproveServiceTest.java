package cn.shopex.ecshopx.orders.service.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderAuditApproveServiceTest {

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
	}

	@Mock private NormalOrdersMapper normalOrdersMapper;
	@Mock private OrderProcessLogPublishPort orderProcessLogPublishPort;
	@InjectMocks private OrderAuditApproveService service;

	@Test
	void approveProcessingOrder() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(pending(0));
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		service.approve(1L, 1001L, "admin", 8L, "ops");
		verify(orderProcessLogPublishPort).publish(any());
	}

	@Test
	void approveCrossBorderProcessingOrder() {
		when(normalOrdersMapper.selectOne(any())).thenReturn(pending(1));
		when(normalOrdersMapper.update(any(), any())).thenReturn(1);
		service.approve(1L, 1001L, "admin", 8L, "ops");
		verify(normalOrdersMapper).update(any(), any());
	}

	@Test
	void alreadyApprovedIsIdempotent() {
		NormalOrders order = pending(0);
		order.setAuditStatus("approved");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		service.approve(1L, 1001L, "admin", 8L, "ops");
		verify(normalOrdersMapper, never()).update(any(), any());
		verify(orderProcessLogPublishPort, never()).publish(any());
	}

	@Test
	void unpaidRejected() {
		NormalOrders order = pending(0);
		order.setOrderStatus("NOTPAY");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);
		ResourceException ex =
				assertThrows(
						ResourceException.class, () -> service.approve(1L, 1001L, "admin", 8L, "ops"));
		assertEquals("订单当前不可审核", ex.getMessage());
	}

	private static NormalOrders pending(int type) {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(1L);
		order.setOrderId(1001L);
		order.setType(type);
		order.setOrderStatus("PAYED");
		order.setDeliveryStatus("PENDING");
		order.setCancelStatus("NO_APPLY_CANCEL");
		order.setAuditStatus("processing");
		return order;
	}
}