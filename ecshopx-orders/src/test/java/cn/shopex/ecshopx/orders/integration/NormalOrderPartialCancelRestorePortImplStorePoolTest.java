package cn.shopex.ecshopx.orders.integration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.inventory.ItemInventoryLineContext;
import cn.shopex.ecshopx.common.port.order.OrderCancelItemStoreRestorePort;
import cn.shopex.ecshopx.common.port.order.OrderPresaleStockReleasePort;
import cn.shopex.ecshopx.common.port.order.PartialCancelPromotionRestorePort;
import cn.shopex.ecshopx.common.port.order.PointsmallPartialCancelItemStorePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NormalOrderPartialCancelRestorePortImplStorePoolTest {

	@Mock NormalOrdersMapper normalOrdersMapper;
	@Mock NormalOrdersItemsMapper normalOrdersItemsMapper;
	@Mock OrderCancelItemStoreRestorePort orderCancelItemStoreRestorePort;
	@Mock OrderPresaleStockReleasePort orderPresaleStockReleasePort;
	@Mock PointsmallPartialCancelItemStorePort pointsmallPartialCancelItemStorePort;
	@Mock PartialCancelPromotionRestorePort partialCancelPromotionRestorePort;

	private NormalOrderPartialCancelRestorePortImpl port;

	@BeforeEach
	void setUp() {
		port = new NormalOrderPartialCancelRestorePortImpl(
				normalOrdersMapper,
				normalOrdersItemsMapper,
				orderCancelItemStoreRestorePort,
				orderPresaleStockReleasePort,
				pointsmallPartialCancelItemStorePort,
				partialCancelPromotionRestorePort);
	}

	@Test
	void partialCancelRestore_passesStorePoolNumToRestorePort() {
		NormalOrders order = new NormalOrders();
		order.setCompanyId(38L);
		order.setOrderId(200L);
		order.setUserId(1L);
		order.setOrderClass("normal");
		order.setReceiptType("logistics");
		when(normalOrdersMapper.selectOne(any())).thenReturn(order);

		NormalOrdersItems item = new NormalOrdersItems();
		item.setCompanyId(38L);
		item.setUserId(1L);
		item.setItemId(9001L);
		item.setNum(5);
		item.setCancelItemNum(2);
		item.setDistributorId(129L);
		item.setIsTotalStore(true);
		item.setStorePoolNum(3);
		when(normalOrdersItemsMapper.selectList(any())).thenReturn(List.of(item));

		port.partialCancelRestore(38L, 200L, true);

		ArgumentCaptor<ItemInventoryLineContext> ctxCap = ArgumentCaptor.forClass(ItemInventoryLineContext.class);
		verify(orderCancelItemStoreRestorePort).restoreStore(ctxCap.capture(), eq(2));
		ItemInventoryLineContext ctx = ctxCap.getValue();
		org.junit.jupiter.api.Assertions.assertEquals(3, ctx.storePoolNum());
		org.junit.jupiter.api.Assertions.assertEquals(129L, ctx.distributorId());
	}
}