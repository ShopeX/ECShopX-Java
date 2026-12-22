package cn.shopex.ecshopx.goods.service.items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.service.inventoryrule.EffectiveSource;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleObservability;
import cn.shopex.ecshopx.goods.service.inventoryrule.InventoryRuleOverrideService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;

/** ECX-11188 / F-235：规则感知合并可售与两段式原子扣减。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OnlineRuleInventoryServiceTest {

	private static final long COMPANY = 100L;
	private static final long DISTRIBUTOR = 11L;
	private static final long ITEM = 1001L;
	private static final String STORE_KEY = "item_store:" + DISTRIBUTOR + "_" + ITEM;
	private static final String WAREHOUSE_KEY = "item_store:" + ITEM;

	@Mock
	private InventoryRuleOverrideService inventoryRuleOverrideService;

	@Mock
	private StringRedisTemplate stringRedisTemplate;

	@Mock
	private ValueOperations<String, String> valueOperations;

	@Mock
	private ItemsMapper itemsMapper;

	@Mock
	private DistributorItemsMapper distributorItemsMapper;

	@Mock
	private ItemStoreService itemStoreService;

	@Mock
	private SupplierItemStoreService supplierItemStoreService;

	private OnlineRuleInventoryService service;

	private List<Map<String, Object>> metricRows;

	@BeforeAll
	static void initTableInfo() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, Items.class);
		TableInfoHelper.initTableInfo(assistant, DistributorItems.class);
	}

	@BeforeEach
	void setUp() {
		when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
		when(itemsMapper.update(isNull(), any())).thenReturn(1);
		when(distributorItemsMapper.update(isNull(), any())).thenReturn(1);
		metricRows = new ArrayList<>();
		InventoryRuleObservability observability = new InventoryRuleObservability(metricRows::add);
		StaticMessageSource messageSource = new StaticMessageSource();
		service = new OnlineRuleInventoryService(
				inventoryRuleOverrideService,
				stringRedisTemplate,
				itemsMapper,
				distributorItemsMapper,
				itemStoreService,
				supplierItemStoreService,
				observability,
				messageSource);
	}

	private void stock(long storePool, long warehouse) {
		DistributorItems rel = new DistributorItems();
		rel.setItemId(ITEM);
		rel.setDistributorId(DISTRIBUTOR);
		rel.setStore(storePool);
		when(distributorItemsMapper.selectOne(any())).thenReturn(rel);
		Items item = new Items();
		item.setItemId(ITEM);
		item.setStore((int) warehouse);
		when(itemsMapper.selectOne(any())).thenReturn(item);
	}

	private void splitResult(String firstKey, String secondKey, long firstTaken, long secondTaken, long firstLeft, long secondLeft, int need) {
		when(stringRedisTemplate.execute(any(RedisScript.class), eq(List.of(firstKey, secondKey)), eq(String.valueOf(need))))
				.thenReturn(List.of(firstTaken, secondTaken, firstLeft, secondLeft));
	}

	@Test
	@DisplayName("AC-001：双来源合并可售 = 门店池 + 仓库池")
	void mergedSellable_bothEnabled_sums() {
		stock(3L, 5L);
		EffectiveSource src = new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM);

		assertEquals(8, service.mergedSellable(src, COMPANY, DISTRIBUTOR, ITEM));
	}

	@Test
	void supplierWarehouseUsesSupplierStockAndDeduction() {
		Items item = new Items();
		item.setItemId(ITEM);
		item.setSupplierItemId(723);
		item.setStore(99);
		when(itemsMapper.selectOne(any())).thenReturn(item);
		when(supplierItemStoreService.getAvailableFromDb(COMPANY, 723L)).thenReturn(7);
		when(supplierItemStoreService.minusSupplierItemStore(723L, 2, COMPANY)).thenReturn(true);
		EffectiveSource source = new EffectiveSource(false, true, true, EffectiveSource.SOURCE_GLOBAL);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM)).thenReturn(source);

		assertEquals(7, service.mergedSellable(source, COMPANY, DISTRIBUTOR, ITEM));
		assertEquals(2, service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 2).warehousePool());
	}

	@Test
	void pickupUsesStoreEvenWhenOnlineStoreSourceIsDisabled() {
		stock(3, 99);
		when(itemStoreService.minusItemStore(ITEM, 2, DISTRIBUTOR, true, COMPANY)).thenReturn(true);
		assertEquals(3, service.storePoolSellable(COMPANY, DISTRIBUTOR, ITEM));
		assertEquals(2, service.deductByStorePoolOnly(COMPANY, ITEM, DISTRIBUTOR, 2).storePool());
	}

	@Test
	@DisplayName("AC-003：仅门店时仓库不计入合并可售")
	void mergedSellable_storeOnly_excludesWarehouse() {
		stock(0L, 5L);
		EffectiveSource src = new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL);

		assertEquals(0, service.mergedSellable(src, COMPANY, DISTRIBUTOR, ITEM));
	}

	@Test
	@DisplayName("自提/同城库存不受线上规则限制")
	void storePoolSellable_storeDisabled_readsShopStock() {
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(false, true, true, EffectiveSource.SOURCE_GLOBAL));

		stock(4, 99);
		assertEquals(4, service.storePoolSellable(COMPANY, DISTRIBUTOR, ITEM));
		verify(inventoryRuleOverrideService, never()).getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM);
	}

	@Test
	@DisplayName("自提/同城：规则开店仓 → 只读门店池")
	void storePoolSellable_storeEnabled_readsStorePoolOnly() {
		stock(3L, 99L);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM));

		assertEquals(3, service.storePoolSellable(COMPANY, DISTRIBUTOR, ITEM));
	}

	@Test
	@DisplayName("自提/同城扣减忽略线上门店库存开关")
	void deductByStorePoolOnly_storeDisabled_deductsShopStock() {
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(false, true, true, EffectiveSource.SOURCE_GLOBAL));

		when(itemStoreService.minusItemStore(ITEM, 1, DISTRIBUTOR, true, COMPANY)).thenReturn(true);
		assertEquals(1, service.deductByStorePoolOnly(COMPANY, ITEM, DISTRIBUTOR, 1).storePool());
		verify(inventoryRuleOverrideService, never()).getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM);
	}

	@Test
	@DisplayName("自提/同城扣减：门店池充足 → 全部门店扣")
	void deductByStorePoolOnly_ok() {
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM));
		when(itemStoreService.minusItemStore(ITEM, 2, DISTRIBUTOR, true, COMPANY)).thenReturn(true);

		OnlineRuleInventoryService.DeductResult out =
				service.deductByStorePoolOnly(COMPANY, ITEM, DISTRIBUTOR, 2);

		assertEquals(true, out.ok());
		assertEquals(2, out.storePool());
		assertEquals(0, out.warehousePool());
	}

	@Test
	@DisplayName("平台单（无门店归属）双来源时门店池不计入，只按仓库池")
	void mergedSellable_platformLine_warehouseOnly() {
		Items item = new Items();
		item.setItemId(ITEM);
		item.setStore(5);
		when(itemsMapper.selectOne(any())).thenReturn(item);
		EffectiveSource src = new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL);

		assertEquals(5, service.mergedSellable(src, COMPANY, 0L, ITEM));
	}

	@Test
	@DisplayName("AC-002：门店优先、门店库存充足 → 全部从门店扣")
	void deduct_dualSourceStoreFirst_fullFromStore() {
		stock(8L, 5L);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM));
		splitResult(STORE_KEY, WAREHOUSE_KEY, 5, 0, 3, 5, 5);

		OnlineRuleInventoryService.DeductResult out = service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 5);

		assertEquals(true, out.ok());
		assertEquals(5, out.storePool());
		assertEquals(0, out.warehousePool());
		verify(distributorItemsMapper).update(isNull(), any());
		verify(itemsMapper, never()).update(isNull(), any());
	}

	@Test
	@DisplayName("AC-002：门店不足 → 先扣门店再扣仓库（两段式分摊）")
	void deduct_dualSourceStoreFirst_splitAcrossPools() {
		stock(3L, 5L);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM));
		splitResult(STORE_KEY, WAREHOUSE_KEY, 3, 2, 0, 3, 5);

		OnlineRuleInventoryService.DeductResult out = service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 5);

		assertEquals(true, out.ok());
		assertEquals(3, out.storePool());
		assertEquals(2, out.warehousePool());
		verify(stringRedisTemplate).execute(any(RedisScript.class), eq(List.of(STORE_KEY, WAREHOUSE_KEY)), eq("5"));
	}

	@Test
	@DisplayName("AC-004：第二池不足 → 回滚第一池并整体失败")
	void deduct_dualSource_rollsBackFirstWhenSecondInsufficient() {
		stock(3L, 1L);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM));
		when(stringRedisTemplate.execute(any(RedisScript.class), anyList(), eq("5"))).thenReturn(List.of());

		OnlineRuleInventoryService.DeductResult out = service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 5);

		assertNull(out);
		verify(valueOperations, never()).increment(any(String.class), anyLong());
		verify(itemsMapper, never()).update(isNull(), any());
		verify(distributorItemsMapper, never()).update(isNull(), any());
	}

	@Test
	@DisplayName("仓库优先：先扣仓库再扣门店")
	void deduct_dualSourceWarehouseFirst() {
		stock(3L, 5L);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, false, EffectiveSource.SOURCE_CUSTOM));
		splitResult(WAREHOUSE_KEY, STORE_KEY, 4, 0, 1, 3, 4);

		OnlineRuleInventoryService.DeductResult out = service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 4);

		assertEquals(true, out.ok());
		assertEquals(0, out.storePool());
		assertEquals(4, out.warehousePool());
		verify(valueOperations, never()).increment(STORE_KEY, -4L);
	}

	@Test
	@DisplayName("AC-003：仅门店、无门店归属的平台单 → 无库存可扣")
	void deduct_storeOnly_platformLine_fails() {
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, 0L, ITEM))
				.thenReturn(new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL));

		assertNull(service.deductByRule(COMPANY, ITEM, 0L, 1));
		verify(itemStoreService, never()).minusItemStore(anyLong(), eq(1), anyLong(), eq(true), anyLong());
	}

	@Test
	@DisplayName("单来源仓库 → 走现有 Redis-first 单池扣减")
	void deduct_warehouseOnly_delegates() {
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(false, true, true, EffectiveSource.SOURCE_GLOBAL));
		when(itemStoreService.minusItemStore(ITEM, 2, 0L, false, COMPANY)).thenReturn(true);

		OnlineRuleInventoryService.DeductResult out = service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 2);

		assertEquals(true, out.ok());
		assertEquals(0, out.storePool());
		assertEquals(2, out.warehousePool());
	}

	@Test
	@DisplayName("规则未启用任何来源 → 拒绝扣减")
	void deduct_noSourceEnabled_fails() {
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(false, false, true, EffectiveSource.SOURCE_CUSTOM));

		assertNull(service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 1));
	}

	@Test
	@DisplayName("取消返还按订单行分摊回补：门店池 + 仓库池")
	void restoreBySplit_restoresBothPools() {
		when(itemStoreService.minusItemStore(ITEM, -3, DISTRIBUTOR, true, COMPANY)).thenReturn(true);
		when(itemStoreService.minusItemStore(ITEM, -2, 0L, false, COMPANY)).thenReturn(true);
		service.restoreBySplit(COMPANY, ITEM, DISTRIBUTOR, 3, 5);

		verify(itemStoreService).minusItemStore(ITEM, -3, DISTRIBUTOR, true, COMPANY);
		verify(itemStoreService).minusItemStore(ITEM, -2, 0L, false, COMPANY);
	}

	@Test
	@DisplayName("批量合并可售：列表多 SKU 一次解析")
	void mergedSellableBatch_mapsPerItem() {
		DistributorItems rel = new DistributorItems();
		rel.setItemId(ITEM);
		rel.setDistributorId(DISTRIBUTOR);
		rel.setStore(2L);
		when(distributorItemsMapper.selectList(any())).thenReturn(List.of(rel));
		Items item = new Items();
		item.setItemId(ITEM);
		item.setStore(6);
		when(itemsMapper.selectList(any())).thenReturn(List.of(item));
		when(inventoryRuleOverrideService.getEffectiveSourceBatch(eq(COMPANY), eq(DISTRIBUTOR), any()))
				.thenReturn(Map.of(ITEM, new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM)));

		Map<Long, Integer> out = service.mergedSellableBatch(COMPANY, DISTRIBUTOR, List.of(ITEM));

		assertEquals(8, out.get(ITEM));
		assertTrue(out.containsKey(ITEM));
	}

	@Test
	@DisplayName("详情合并可售：主+规格 store 改写并重算 item_total_store")
	void applyMergedSellableToDetail_rewritesStoreAndTotal() {
		long sku2 = 1002L;
		DistributorItems rel1 = new DistributorItems();
		rel1.setItemId(ITEM);
		rel1.setDistributorId(DISTRIBUTOR);
		rel1.setStore(2L);
		DistributorItems rel2 = new DistributorItems();
		rel2.setItemId(sku2);
		rel2.setDistributorId(DISTRIBUTOR);
		rel2.setStore(3L);
		when(distributorItemsMapper.selectList(any())).thenReturn(List.of(rel1, rel2));
		Items item1 = new Items();
		item1.setItemId(ITEM);
		item1.setStore(6);
		Items item2 = new Items();
		item2.setItemId(sku2);
		item2.setStore(4);
		when(itemsMapper.selectList(any())).thenReturn(List.of(item1, item2));
		when(inventoryRuleOverrideService.getEffectiveSourceBatch(eq(COMPANY), eq(DISTRIBUTOR), any()))
				.thenReturn(Map.of(
						ITEM, new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM),
						sku2, new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM)));

		Map<String, Object> detail = new HashMap<>();
		detail.put("item_id", ITEM);
		detail.put("store", 999);
		detail.put("item_total_store", 9999);
		Map<String, Object> spec1 = new HashMap<>();
		spec1.put("item_id", ITEM);
		spec1.put("store", 111);
		Map<String, Object> spec2 = new HashMap<>();
		spec2.put("item_id", sku2);
		spec2.put("store", 222);
		detail.put("spec_items", new ArrayList<>(List.of(spec1, spec2)));

		service.applyMergedSellableToDetail(detail, COMPANY, DISTRIBUTOR, ITEM);

		assertEquals(8, detail.get("store"));
		assertEquals(8, spec1.get("store"));
		assertEquals(7, spec2.get("store"));
		assertEquals(15, detail.get("item_total_store"));
		assertFalse(detail.containsKey("is_total_store"));
	}

	@Test
	@DisplayName("详情合并账面时同步写入启用池的合并冻结")
	void applyMergedSellableToDetail_rewritesFrozenWithEnabledPools() {
		long sku2 = 1002L;
		DistributorItems rel1 = new DistributorItems();
		rel1.setItemId(ITEM);
		rel1.setDistributorId(DISTRIBUTOR);
		rel1.setStore(2L);
		rel1.setStoreFrozen(1L);
		DistributorItems rel2 = new DistributorItems();
		rel2.setItemId(sku2);
		rel2.setDistributorId(DISTRIBUTOR);
		rel2.setStore(3L);
		rel2.setStoreFrozen(0L);
		when(distributorItemsMapper.selectList(any())).thenReturn(List.of(rel1, rel2));
		Items item1 = new Items();
		item1.setItemId(ITEM);
		item1.setStore(6);
		item1.setStoreFrozen(2);
		Items item2 = new Items();
		item2.setItemId(sku2);
		item2.setStore(4);
		item2.setStoreFrozen(1);
		when(itemsMapper.selectList(any())).thenReturn(List.of(item1, item2));
		when(inventoryRuleOverrideService.getEffectiveSourceBatch(eq(COMPANY), eq(DISTRIBUTOR), any()))
				.thenReturn(Map.of(
						ITEM, new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM),
						sku2, new EffectiveSource(true, false, true, EffectiveSource.SOURCE_CUSTOM)));

		Map<String, Object> detail = new HashMap<>();
		detail.put("item_id", ITEM);
		detail.put("store", 999);
		detail.put("store_frozen", 99);
		Map<String, Object> spec1 = new HashMap<>();
		spec1.put("item_id", ITEM);
		spec1.put("store", 111);
		spec1.put("store_frozen", 88);
		Map<String, Object> spec2 = new HashMap<>();
		spec2.put("item_id", sku2);
		spec2.put("store", 222);
		spec2.put("store_frozen", 77);
		detail.put("spec_items", new ArrayList<>(List.of(spec1, spec2)));

		service.applyMergedSellableToDetail(detail, COMPANY, DISTRIBUTOR, ITEM);

		assertEquals(8, detail.get("store"));
		assertEquals(3, detail.get("store_frozen"));
		assertEquals(8, spec1.get("store"));
		assertEquals(3, spec1.get("store_frozen"));
		assertEquals(3, spec2.get("store"));
		assertEquals(0, spec2.get("store_frozen"));
	}

	@Test
	@DisplayName("F-236：店务收银仅门店，规则开仓也不跨仓")
	void deduct_offline_storeOnly_neverTouchesWarehouse() {
		stock(3L, 10L);
		when(inventoryRuleOverrideService.getOfflineEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL));
		when(itemStoreService.minusItemStore(ITEM, 3, DISTRIBUTOR, true, COMPANY)).thenReturn(true);

		OnlineRuleInventoryService.DeductResult out =
				service.deductByOfflineStoreOnly(COMPANY, ITEM, DISTRIBUTOR, 3);

		assertEquals(true, out.ok());
		assertEquals(3, out.storePool());
		assertEquals(0, out.warehousePool());
		verify(valueOperations, never()).increment(eq(WAREHOUSE_KEY), anyLong());
		when(itemStoreService.minusItemStore(ITEM, 4, DISTRIBUTOR, true, COMPANY)).thenReturn(false);
		assertNull(service.deductByOfflineStoreOnly(COMPANY, ITEM, DISTRIBUTOR, 4));
	}

	@Test
	@DisplayName("F-236：店务立即买仅扣总部仓")
	void deduct_offline_warehouseOnly() {
		when(inventoryRuleOverrideService.getOfflineEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL));
		when(itemStoreService.minusItemStore(ITEM, 2, 0L, false, COMPANY)).thenReturn(true);

		OnlineRuleInventoryService.DeductResult out =
				service.deductByOfflineWarehouseOnly(COMPANY, ITEM, DISTRIBUTOR, 2);

		assertEquals(true, out.ok());
		assertEquals(0, out.storePool());
		assertEquals(2, out.warehousePool());
		verify(itemStoreService, never()).minusItemStore(ITEM, 2, DISTRIBUTOR, true, COMPANY);
	}

	@Test
	@DisplayName("F-236 AC-002：线下仓库关闭、门店 0 → 仅门店池扣减失败")
	void deduct_offline_warehouseDisabled_failsWhenStoreInsufficient() {
		when(inventoryRuleOverrideService.getOfflineEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL));
		when(itemStoreService.minusItemStore(ITEM, 1, DISTRIBUTOR, true, COMPANY)).thenReturn(false);

		assertNull(service.deductByOfflineRule(COMPANY, ITEM, DISTRIBUTOR, 1));
		verify(valueOperations, never()).increment(WAREHOUSE_KEY, -1L);
	}

	@Test
	@DisplayName("F-236 AC-004：门店 0 → 收银扣减失败（不跨仓）")
	void deduct_offline_bothZero_fails() {
		when(inventoryRuleOverrideService.getOfflineEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM));
		when(itemStoreService.minusItemStore(ITEM, 1, DISTRIBUTOR, true, COMPANY)).thenReturn(false);

		assertNull(service.deductByOfflineStoreOnly(COMPANY, ITEM, DISTRIBUTOR, 1));
		verify(valueOperations, never()).increment(eq(WAREHOUSE_KEY), anyLong());
	}

	@Test
	@DisplayName("线下无门店归属 → 拒绝（线下销售必有门店）")
	void deduct_offline_noDistributor_fails() {
		assertNull(service.deductByOfflineRule(COMPANY, ITEM, 0L, 1));
		verify(itemStoreService, never()).minusItemStore(anyLong(), eq(1), anyLong(), eq(true), anyLong());
	}

	@Test
	@DisplayName("F-238 AC-003：规则读取异常 → 明确不可用错误且不扣减")
	void deduct_ruleReadFails_throwsUnavailable() {
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenThrow(new RuntimeException("connection reset"));

		ResourceException ex =
				assertThrows(ResourceException.class, () -> service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 1));
		assertTrue(ex.getMessage().contains("暂不可用") || ex.getMessage().contains("INVENTORY_RULE"));
		verify(itemStoreService, never()).minusItemStore(anyLong(), anyInt(), anyLong(), eq(true), anyLong());
		assertEquals(1, metricRows.stream().filter(r -> "rule_read_fail".equals(r.get("event"))).count());
	}

	@Test
	@DisplayName("F-238 AC-003：Redis 超时类异常 → 明确不可用错误")
	void deduct_redisTimeout_throwsUnavailable() {
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(false, true, true, EffectiveSource.SOURCE_GLOBAL));
		when(itemStoreService.minusItemStore(ITEM, 1, 0L, false, COMPANY))
				.thenThrow(new RuntimeException("Redis command timed out"));

		ResourceException ex =
				assertThrows(ResourceException.class, () -> service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 1));
		assertTrue(ex.getMessage().contains("暂不可用") || ex.getMessage().contains("INVENTORY_RULE"));
		Map<String, Object> fail =
				metricRows.stream().filter(r -> "deduct_fail".equals(r.get("event"))).findFirst().orElseThrow();
		assertEquals("timeout", fail.get("reason"));
	}
	private void supplierStock(long shop, int warehouse) {
		stock(shop, 99);
		Items item = new Items();
		item.setItemId(ITEM);
		item.setSupplierItemId(723);
		item.setStore(99);
		when(itemsMapper.selectOne(any())).thenReturn(item);
		when(supplierItemStoreService.getStoreFromDb(COMPANY, 723L)).thenReturn(warehouse);
		when(supplierItemStoreService.getAvailableFromDb(COMPANY, 723L)).thenReturn(warehouse);
	}

	@Test
	void supplierStoreFirstSplitsIntoSupplierWarehouse() {
		supplierStock(3, 5);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM));
		splitResult(STORE_KEY, "supplier_item_store:723", 3, 2, 0, 3, 5);
		assertEquals(new OnlineRuleInventoryService.DeductResult(true, 3, 2),
				service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 5));
		verify(supplierItemStoreService).writeStoreToDb(COMPANY, 723L, 3);
		verify(itemsMapper, never()).update(isNull(), any());
	}

	@Test
	void supplierWarehouseFirstSplitsIntoShop() {
		supplierStock(4, 2);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, false, EffectiveSource.SOURCE_CUSTOM));
		splitResult("supplier_item_store:723", STORE_KEY, 2, 3, 0, 1, 5);
		assertEquals(new OnlineRuleInventoryService.DeductResult(true, 3, 2),
				service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 5));
		verify(supplierItemStoreService).writeStoreToDb(COMPANY, 723L, 0);
		verify(itemsMapper, never()).update(isNull(), any());
	}

	@Test
	void supplierDualSourceInsufficientLeavesBothPoolsUntouched() {
		supplierStock(1, 1);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM));
		when(stringRedisTemplate.execute(any(RedisScript.class), anyList(), eq("5"))).thenReturn(List.of());
		assertNull(service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 5));
		verify(supplierItemStoreService, never()).writeStoreToDb(anyLong(), anyLong(), anyInt());
		verify(distributorItemsMapper, never()).update(isNull(), any());
	}

	@Test
	void supplierStoreOnlyNeverUsesWarehouse() {
		supplierStock(3, 9);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL));
		when(itemStoreService.minusItemStore(ITEM, 2, DISTRIBUTOR, true, COMPANY)).thenReturn(true);
		assertEquals(3, service.mergedSellable(new EffectiveSource(true, false, true, "global"), COMPANY, DISTRIBUTOR, ITEM));
		assertEquals(2, service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 2).storePool());
		verify(supplierItemStoreService, never()).minusSupplierItemStore(anyLong(), anyInt(), anyLong());
	}

	@Test
	void supplierOfflineWarehouseRequiresEmptyShopAndEnabledWarehouse() {
		supplierStock(0, 9);
		when(inventoryRuleOverrideService.getOfflineEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, false, true, EffectiveSource.SOURCE_GLOBAL));
		assertNull(service.deductByOfflineWarehouseOnly(COMPANY, ITEM, DISTRIBUTOR, 2));
		when(inventoryRuleOverrideService.getOfflineEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_GLOBAL));
		DistributorItems shop = new DistributorItems();
		shop.setStore(1L);
		when(distributorItemsMapper.selectOne(any())).thenReturn(shop);
		assertNull(service.deductByOfflineWarehouseOnly(COMPANY, ITEM, DISTRIBUTOR, 2));
		shop.setStore(0L);
		when(supplierItemStoreService.minusSupplierItemStore(723L, 2, COMPANY)).thenReturn(true);
		assertEquals(2, service.deductByOfflineWarehouseOnly(COMPANY, ITEM, DISTRIBUTOR, 2).warehousePool());
	}

	@Test
	void supplierRestoreSplitReturnsShopAndSupplierWarehouse() {
		supplierStock(0, 0);
		when(itemStoreService.minusItemStore(ITEM, -3, DISTRIBUTOR, true, COMPANY)).thenReturn(true);
		when(supplierItemStoreService.minusSupplierItemStore(723L, -2, COMPANY)).thenReturn(true);
		service.restoreBySplit(COMPANY, ITEM, DISTRIBUTOR, 3, 5);
		verify(itemStoreService).minusItemStore(ITEM, -3, DISTRIBUTOR, true, COMPANY);
		verify(supplierItemStoreService).minusSupplierItemStore(723L, -2, COMPANY);
		verify(itemStoreService, never()).minusItemStore(ITEM, -2, 0L, false, COMPANY);
	}

	@Test
	void supplierWarehouseOnlyRestoreWorksWithoutShop() {
		supplierStock(0, 0);
		when(supplierItemStoreService.minusSupplierItemStore(723L, -2, COMPANY)).thenReturn(true);
		service.restoreBySplit(COMPANY, ITEM, 0L, 0, 2);
		verify(supplierItemStoreService).minusSupplierItemStore(723L, -2, COMPANY);
	}

	@Test
	void supplierDualSourceDatabaseFailureReturnsBothTakenQuantities() {
		supplierStock(3, 5);
		when(inventoryRuleOverrideService.getEffectiveSource(COMPANY, DISTRIBUTOR, ITEM))
				.thenReturn(new EffectiveSource(true, true, true, EffectiveSource.SOURCE_CUSTOM));
		splitResult(STORE_KEY, "supplier_item_store:723", 3, 2, 0, 3, 5);
		org.mockito.Mockito.doThrow(new IllegalStateException("database unavailable"))
				.when(supplierItemStoreService).writeStoreToDb(COMPANY, 723L, 3);
		assertThrows(ResourceException.class, () -> service.deductByRule(COMPANY, ITEM, DISTRIBUTOR, 5));
		verify(valueOperations).increment(STORE_KEY, 3L);
		verify(valueOperations).increment("supplier_item_store:723", 2L);
	}

	@Test
	void supplierRestoreFailureCompensatesAlreadyRestoredShopStock() {
		supplierStock(0, 0);
		when(itemStoreService.minusItemStore(ITEM, -3, DISTRIBUTOR, true, COMPANY)).thenReturn(true);
		when(supplierItemStoreService.minusSupplierItemStore(723L, -2, COMPANY))
				.thenThrow(new ResourceException("supplier stock unavailable"));
		assertThrows(ResourceException.class,
				() -> service.restoreBySplit(COMPANY, ITEM, DISTRIBUTOR, 3, 5));
		verify(itemStoreService).minusItemStore(ITEM, 3, DISTRIBUTOR, true, COMPANY);
	}

}
