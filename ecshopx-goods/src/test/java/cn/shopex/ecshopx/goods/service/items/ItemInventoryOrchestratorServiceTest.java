package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.inventory.ItemInventoryLineContext;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemInventoryOrchestratorServiceTest {

	@Mock
	private ItemStoreService itemStoreService;
	@Mock
	private OnlineRuleInventoryService onlineRuleInventoryService;
	@Mock
	private SupplierItemStoreService supplierItemStoreService;
	@Mock
	private ItemsMapper itemsMapper;

	@Mock
	private cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver productModelResolver;

	private ItemInventoryOrchestratorService service;

	@BeforeEach
	void setUp() {
		service = new ItemInventoryOrchestratorService(
				itemStoreService,
				supplierItemStoreService,
				new InventoryDeductTargetResolver(),
				itemsMapper,
				onlineRuleInventoryService, productModelResolver);
	}

	@Test
	@DisplayName("is_total_store=true：扣 itemId key，回写 items（对齐 PHP）")
	void totalStoreDeductsPlainItemKeyOntoItems() {
		Items item = new Items();
		item.setItemId(16L);
		item.setDistributorId(3008);
		item.setSupplierId(0);
		item.setSupplierItemId(0);
		when(itemsMapper.selectOne(org.mockito.ArgumentMatchers.<LambdaQueryWrapper<Items>>any())).thenReturn(item);
		when(itemStoreService.minusItemStore(16L, 1, 0L, false, 1L)).thenReturn(true);

		ItemInventoryLineContext ctx =
				ItemInventoryLineContext.of(1L, 16L, 0L, 3008L, true, "logistics", 0L);
		assertTrue(service.minusItemStore(ctx, 1));

		verify(itemStoreService).minusItemStore(eq(16L), eq(1), eq(0L), eq(false), eq(1L));
	}

	@Test
	@DisplayName("is_total_store=false：扣请求店前缀 key，回写 distributor_items")
	void shopIndependentWritesDistributorItems() {
		Items item = new Items();
		item.setItemId(16L);
		item.setDistributorId(0);
		when(itemsMapper.selectOne(org.mockito.ArgumentMatchers.<LambdaQueryWrapper<Items>>any())).thenReturn(item);
		when(itemStoreService.minusItemStore(16L, 2, 3008L, true, 1L)).thenReturn(true);

		ItemInventoryLineContext ctx =
				ItemInventoryLineContext.of(1L, 16L, 0L, 3008L, false, "ziti", 0L);
		assertTrue(service.minusItemStore(ctx, 2));

		verify(itemStoreService).minusItemStore(eq(16L), eq(2), eq(3008L), eq(true), eq(1L));
	}

	@Test
	@DisplayName("平台商品 is_total_store=true：扣 itemId key，回写 items")
	void platformHqDeductsPlainItemKey() {
		Items item = new Items();
		item.setItemId(16L);
		item.setDistributorId(0);
		when(itemsMapper.selectOne(org.mockito.ArgumentMatchers.<LambdaQueryWrapper<Items>>any())).thenReturn(item);
		when(itemStoreService.minusItemStore(16L, 1, 0L, false, 1L)).thenReturn(true);

		ItemInventoryLineContext ctx =
				ItemInventoryLineContext.of(1L, 16L, 0L, 3008L, true, "ziti", 0L);
		assertTrue(service.minusItemStore(ctx, 1));

		verify(itemStoreService).minusItemStore(eq(16L), eq(1), eq(0L), eq(false), eq(1L));
	}

	@Test
	@DisplayName("立即买取消：store_pool_num=0 且 is_total_store → 分池仅回仓")
	void restore_warehouseOnlyFastBuy_usesSplit() {
		ItemInventoryLineContext ctx =
				ItemInventoryLineContext.of(1L, 16L, 0L, 3008L, true, "logistics", 0L, 0);
		service.restoreItemStore(ctx, 2);
		verify(onlineRuleInventoryService).restoreBySplit(1L, 16L, 3008L, 0, 2);
		verify(itemStoreService, never()).minusItemStore(anyLong(), anyInt(), anyLong(), anyBoolean(), anyLong());
	}
	@Test
	void standardSupplierSplitRestoreUsesRecordedPoolQuantities() {
		when(productModelResolver.isOnlineInventoryRuleConsumerEnabled(1L)).thenReturn(true);
		service.restoreItemStore(ItemInventoryLineContext.of(1L, 16L, 9L, 3008L, true, "logistics", 0L, 3), 5);
		verify(onlineRuleInventoryService).restoreBySplit(1L, 16L, 3008L, 3, 5);
		verify(supplierItemStoreService, never()).minusSupplierItemStore(anyLong(), anyInt(), anyLong());
	}

	@Test
	void standardSupplierWarehouseRestoreWithoutShopUsesWarehousePool() {
		when(productModelResolver.isOnlineInventoryRuleConsumerEnabled(1L)).thenReturn(true);
		service.restoreItemStore(ItemInventoryLineContext.of(1L, 16L, 9L, 0L, true, "logistics", 0L, 0), 2);
		verify(onlineRuleInventoryService).restoreBySplit(1L, 16L, 0L, 0, 2);
	}

	@Test
	void bbcSupplierRestoreKeepsLegacySupplierRouting() {
		Items item = new Items();
		item.setSupplierItemId(723);
		when(itemsMapper.selectOne(org.mockito.ArgumentMatchers.<LambdaQueryWrapper<Items>>any())).thenReturn(item);
		when(supplierItemStoreService.minusSupplierItemStore(723L, -2, 1L)).thenReturn(true);
		service.restoreItemStore(ItemInventoryLineContext.of(1L, 16L, 9L, 3008L, true, "logistics", 0L, 0), 2);
		verify(supplierItemStoreService).minusSupplierItemStore(723L, -2, 1L);
		verify(onlineRuleInventoryService, never()).restoreBySplit(anyLong(), anyLong(), anyLong(), anyInt(), anyInt());
	}

}
