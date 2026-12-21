package cn.shopex.ecshopx.orders.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.resource.OrderCancelResourceReleaseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NormalOrderPartialCancelRestorePortImplStorePoolTest {

	@Mock NormalOrdersMapper normalOrdersMapper;
	@Mock NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock OrderCancelResourceReleaseService orderCancelResourceReleaseService;

	private NormalOrderPartialCancelRestorePortImpl port;

	@BeforeEach
	void setUp() {
		port =
				new NormalOrderPartialCancelRestorePortImpl(
						normalOrdersMapper, normalOrdersItemsMapper, orderCancelResourceReleaseService);
	}

	@Test
	void partialCancelRestore_onApprove_releasesByCancelQty() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(38L);
		order.setOrderId(200L);
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		port.partialCancelRestore(38L, 200L, true);

		verify(orderCancelResourceReleaseService).releaseAlreadyCanceledQty(38L, 200L);
	}
}
