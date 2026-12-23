package cn.shopex.ecshopx.goods.service.distributor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.repository.ItemsListQueryRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRelCatsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.goods.service.ItemsCategoryDistributorIdResolver;
import cn.shopex.ecshopx.goods.service.ItemsListMultiLangApplier;
import cn.shopex.ecshopx.goods.service.items.ItemsMedicineService;
import cn.shopex.ecshopx.goods.service.items.ItemsSkuListAssembler;
import cn.shopex.ecshopx.goods.service.items.OnsalePlatformStoreSupport;
import cn.shopex.ecshopx.crossborder.mapper.OriginCountryMapper;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.repository.DistributorItemsRepository;
import cn.shopex.ecshopx.goods.repository.ItemsAttributesRepository;
import cn.shopex.ecshopx.common.config.LangueProperties;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DistributorItemsRelListCoreServiceTest {

	@Mock private ItemsCategoryDistributorIdResolver itemsCategoryDistributorIdResolver;
	@Mock private ItemsListQueryRepository itemsListQueryRepository;
	@Mock private DistributorItemsRepository distributorItemsRepository;
	@Mock private ItemsListMultiLangApplier itemsListMultiLangApplier;
	@Mock private ItemsRepository itemsRepository;
	@Mock private ItemsRelCatsRepository itemsRelCatsRepository;
	@Mock private OriginCountryMapper originCountryMapper;
	@Mock private DistributorItemsListSkuSpecApplier distributorItemsListSkuSpecApplier;
	@Mock private ItemsSkuListAssembler itemsSkuListAssembler;
	@Mock private ItemsMedicineService itemsMedicineService;
	@Mock private ItemsAttributesRepository itemsAttributesRepository;
	@Mock private LangueProperties langueProperties;

	private DistributorItemsRelListCoreService service;

	@BeforeEach
	void setUp() {
		service = new DistributorItemsRelListCoreService(
				itemsCategoryDistributorIdResolver,
				itemsListQueryRepository,
				distributorItemsRepository,
				itemsListMultiLangApplier,
				itemsRepository,
				itemsRelCatsRepository,
				originCountryMapper,
				distributorItemsListSkuSpecApplier,
				itemsSkuListAssembler,
				itemsMedicineService,
				itemsAttributesRepository,
				langueProperties);
	}

	@Test
	@DisplayName("standard 模式直营店列表也按 distribution_distributor_items 过滤")
	void query_standardMode_alwaysAppliesDistributorItemsJoin() {
		when(itemsCategoryDistributorIdResolver.resolveProductModel(38L)).thenReturn("standard");
		when(itemsListQueryRepository.countByParams(anyMap())).thenReturn(0L);

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("distributor_id", 269L);
		filter.put("is_default_true", Boolean.TRUE);
		service.query(38L, 269L, filter, 10, 1, new LinkedHashMap<>(), "zh-CN");

		ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
		verify(itemsListQueryRepository).countByParams(captor.capture());
		Map<String, Object> qp = captor.getValue();
		assertTrue(Boolean.TRUE.equals(qp.get(ItemsListQueryRepository.KEY_DIST_REL_VIRT_JOIN)));
		assertEquals(269L, qp.get(ItemsListQueryRepository.KEY_DIST_REL_VIRT_DISTRIBUTOR_ID));
		assertFalse(qp.containsKey(ItemsListQueryRepository.KEY_DISTRIBUTOR_ID_EQ));
	}

	@Test
	@DisplayName("is_can_sale 筛选映射到 goods_can_sale（与 PHP 一致）")
	void query_standardMode_mapsCanSaleFilterToGoodsCanSale() {
		when(itemsCategoryDistributorIdResolver.resolveProductModel(38L)).thenReturn("standard");
		when(itemsListQueryRepository.countByParams(anyMap())).thenReturn(0L);

		Map<String, Object> filter = new LinkedHashMap<>();
		filter.put("distributor_id", 269L);
		filter.put("__dist_is_can_sale_filter", Boolean.TRUE);
		service.query(38L, 269L, filter, 10, 1, new LinkedHashMap<>(), "zh-CN");

		ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
		verify(itemsListQueryRepository).countByParams(captor.capture());
		assertEquals(Boolean.TRUE, captor.getValue().get(ItemsListQueryRepository.KEY_DIST_REL_VIRT_GOODS_CAN_SALE));
	}

	@Test
	@DisplayName("门店关联：同时返回平台/门店价与平台/门店库存，distributor_store 兼容别名")
	void applyDistributorSkuReplace_dualPriceAndStore() {
		DistributorItems di = new DistributorItems();
		di.setItemId(7666L);
		di.setStore(5L);
		di.setPrice(19900L);
		di.setIsTotalStore(false);
		di.setIsCanSale(true);
		di.setGoodsCanSale(true);
		when(distributorItemsRepository.listByDistributorAndItemIds(eq(38L), eq(289L), any()))
				.thenReturn(List.of(di));

		List<Map<String, Object>> rows = new ArrayList<>();
		Map<String, Object> row = new HashMap<>();
		row.put("item_id", 7666L);
		row.put("distributor_id", 0L);
		row.put("store", 94);
		row.put("price", 8800);
		row.put("approve_status", "onsale");
		rows.add(row);

		service.applyDistributorSkuReplace(38L, 289L, rows, true);

		assertEquals(false, rows.get(0).get("is_total_store"));
		assertEquals(8800, rows.get(0).get("platform_price"));
		assertEquals(19900, rows.get(0).get("price"));
		assertEquals(94, rows.get(0).get("platform_store"));
		assertEquals(94, rows.get(0).get("logistics_store"));
		assertEquals(5, rows.get(0).get("store"));
		assertEquals(5, rows.get(0).get("distributor_store"));
		assertEquals(289L, rows.get(0).get("distributor_id"));
		assertEquals("onsale", rows.get(0).get("approve_status"));
		OnsalePlatformStoreSupport.appendPlatformStoreForOnsaleSkuList(rows, true);
		assertEquals(94, rows.get(0).get("platform_store"));
	}

	@Test
	@DisplayName("is_total_store=true 也覆盖门店价与门店库存，平台值写入 platform_*")
	void applyDistributorSkuReplace_totalStore_stillOverlaysShopPriceAndStore() {
		DistributorItems di = new DistributorItems();
		di.setItemId(7666L);
		di.setStore(5L);
		di.setPrice(19900L);
		di.setIsTotalStore(true);
		di.setIsCanSale(true);
		di.setGoodsCanSale(true);
		when(distributorItemsRepository.listByDistributorAndItemIds(eq(38L), eq(289L), any()))
				.thenReturn(List.of(di));

		List<Map<String, Object>> rows = new ArrayList<>();
		Map<String, Object> row = new HashMap<>();
		row.put("item_id", 7666L);
		row.put("store", 94);
		row.put("price", 8800);
		row.put("approve_status", "instock");
		rows.add(row);

		service.applyDistributorSkuReplace(38L, 289L, rows, true);

		assertEquals(true, rows.get(0).get("is_total_store"));
		assertEquals(8800, rows.get(0).get("platform_price"));
		assertEquals(19900, rows.get(0).get("price"));
		assertEquals(94, rows.get(0).get("platform_store"));
		assertEquals(94, rows.get(0).get("logistics_store"));
		assertEquals(5, rows.get(0).get("store"));
		assertEquals(5, rows.get(0).get("distributor_store"));
		assertEquals("onsale", rows.get(0).get("approve_status"));
	}

	@Test
	@DisplayName("SKU 覆盖后门店 store_frozen 与门店账面同池，平台冻结写入 platform/logistics")
	void applyDistributorSkuReplace_writesShopFrozenFromDistributorItems() {
		DistributorItems di = new DistributorItems();
		di.setItemId(7666L);
		di.setStore(5L);
		di.setStoreFrozen(2L);
		di.setPrice(19900L);
		di.setIsTotalStore(false);
		di.setIsCanSale(true);
		di.setGoodsCanSale(true);
		when(distributorItemsRepository.listByDistributorAndItemIds(eq(38L), eq(289L), any()))
				.thenReturn(List.of(di));

		List<Map<String, Object>> rows = new ArrayList<>();
		Map<String, Object> row = new HashMap<>();
		row.put("item_id", 7666L);
		row.put("store", 94);
		row.put("store_frozen", 7);
		row.put("price", 8800);
		rows.add(row);

		service.applyDistributorSkuReplace(38L, 289L, rows, true);

		assertEquals(5, rows.get(0).get("store"));
		assertEquals(2, rows.get(0).get("store_frozen"));
		assertEquals(94, rows.get(0).get("platform_store"));
		assertEquals(7, rows.get(0).get("platform_store_frozen"));
		assertEquals(7, rows.get(0).get("logistics_store_frozen"));
	}

	@Test
	@DisplayName("SPU 列表分别汇总平台库存与门店库存")
	void dealListStoreBySpuForDistributor_sumsPlatformAndShopSeparately() {
		cn.shopex.ecshopx.goods.domain.Items sku1 = new cn.shopex.ecshopx.goods.domain.Items();
		sku1.setItemId(1001L);
		sku1.setGoodsId(1000L);
		sku1.setStore(10);
		cn.shopex.ecshopx.goods.domain.Items sku2 = new cn.shopex.ecshopx.goods.domain.Items();
		sku2.setItemId(1002L);
		sku2.setGoodsId(1000L);
		sku2.setStore(20);
		when(itemsRepository.listItemIdGoodsIdStoreByCompanyAndGoodsIds(eq(38L), any()))
				.thenReturn(List.of(sku1, sku2));

		DistributorItems di1 = new DistributorItems();
		di1.setItemId(1001L);
		di1.setStore(3L);
		DistributorItems di2 = new DistributorItems();
		di2.setItemId(1002L);
		di2.setStore(4L);
		when(distributorItemsRepository.listByDistributorAndItemIds(eq(38L), eq(289L), any()))
				.thenReturn(List.of(di1, di2));

		List<Map<String, Object>> rows = new ArrayList<>();
		Map<String, Object> row = new HashMap<>();
		row.put("item_id", 1001L);
		row.put("goods_id", 1000L);
		row.put("store", 10);
		rows.add(row);

		service.dealListStoreBySpuForDistributor(38L, 289L, rows);

		assertEquals(30, rows.get(0).get("platform_store"));
		assertEquals(30, rows.get(0).get("logistics_store"));
		assertEquals(7, rows.get(0).get("store"));
		assertEquals(7, rows.get(0).get("distributor_store"));
		assertEquals(1, rows.get(0).get("v_store"));
	}

	@Test
	@DisplayName("SPU 列表 v_store 按门店可用库存，账面仍汇总")
	void dealListStoreBySpuForDistributor_vStoreZeroWhenShopFullyFrozen() {
		cn.shopex.ecshopx.goods.domain.Items sku1 = new cn.shopex.ecshopx.goods.domain.Items();
		sku1.setItemId(1001L);
		sku1.setGoodsId(1000L);
		sku1.setStore(10);
		sku1.setStoreFrozen(10);
		cn.shopex.ecshopx.goods.domain.Items sku2 = new cn.shopex.ecshopx.goods.domain.Items();
		sku2.setItemId(1002L);
		sku2.setGoodsId(1000L);
		sku2.setStore(20);
		sku2.setStoreFrozen(20);
		when(itemsRepository.listItemIdGoodsIdStoreByCompanyAndGoodsIds(eq(38L), any()))
				.thenReturn(List.of(sku1, sku2));

		DistributorItems di1 = new DistributorItems();
		di1.setItemId(1001L);
		di1.setStore(5L);
		di1.setStoreFrozen(5L);
		DistributorItems di2 = new DistributorItems();
		di2.setItemId(1002L);
		di2.setStore(2L);
		di2.setStoreFrozen(2L);
		when(distributorItemsRepository.listByDistributorAndItemIds(eq(38L), eq(289L), any()))
				.thenReturn(List.of(di1, di2));

		List<Map<String, Object>> rows = new ArrayList<>();
		Map<String, Object> row = new HashMap<>();
		row.put("goods_id", 1000L);
		rows.add(row);

		service.dealListStoreBySpuForDistributor(38L, 289L, rows);

		assertEquals(7, rows.get(0).get("store"));
		assertEquals(0, rows.get(0).get("v_store"));
	}

	@Test
	void supplierShopSku_returnsShopPriceAndStockAfterEditing() {
		DistributorItems relation = new DistributorItems();
		relation.setItemId(7666L);
		relation.setPrice(2500L);
		relation.setStore(12L);
		relation.setIsTotalStore(true);
		relation.setIsCanSale(true);
		relation.setGoodsCanSale(true);
		when(distributorItemsRepository.listByDistributorAndItemIds(eq(38L), eq(269L), any()))
				.thenReturn(List.of(relation));
		Map<String, Object> row = new HashMap<>();
		row.put("item_id", 7666L);
		row.put("supplier_id", 9L);
		row.put("supplier_item_id", 512L);
		row.put("distributor_id", 0L);
		row.put("price", 8800);
		row.put("store", 94);

		service.applyDistributorSkuReplace(38L, 269L, List.of(row), true);

		assertEquals(2500, row.get("price"));
		assertEquals(12, row.get("store"));
		assertEquals(8800, row.get("platform_price"));
		assertEquals(94, row.get("platform_store"));
	}

}
