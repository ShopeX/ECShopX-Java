package cn.shopex.ecshopx.goods.service.inventoryrule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.distribution.mapper.DistributorMapper;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleGlobal;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverride;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideDistributor;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideGoods;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleGlobalMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideDistributorMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideGoodsMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.dao.DuplicateKeyException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InventoryRuleOverrideServiceTest {

	@Mock
	private InventoryRuleOverrideMapper overrideMapper;

	@Mock
	private InventoryRuleOverrideGoodsMapper overrideGoodsMapper;

	@Mock
	private InventoryRuleOverrideDistributorMapper overrideDistributorMapper;

	@Mock
	private InventoryRuleGlobalMapper inventoryRuleGlobalMapper;

	@Mock
	private ItemsMapper itemsMapper;

	@Mock
	private DistributorItemsMapper distributorItemsMapper;

	@Mock
	private DistributorMapper distributorMapper;

	@Mock
	private InventoryRuleSaveDebounceGuard saveDebounceGuard;

	private final StaticMessageSource messageSource = new StaticMessageSource();

	private InventoryRuleOverrideService service;

	@BeforeAll
	static void initTableInfo() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, InventoryRuleOverride.class);
		TableInfoHelper.initTableInfo(assistant, InventoryRuleOverrideGoods.class);
		TableInfoHelper.initTableInfo(assistant, InventoryRuleOverrideDistributor.class);
		TableInfoHelper.initTableInfo(assistant, InventoryRuleGlobal.class);
		TableInfoHelper.initTableInfo(assistant, Items.class);
		TableInfoHelper.initTableInfo(assistant, DistributorItems.class);
	}

	@BeforeEach
	void setUp() {
		when(overrideMapper.selectAnyIdForCompanyUpdate(anyLong())).thenReturn(1L);
		doNothing().when(saveDebounceGuard).assertDebounced(any(Long.class), any(), any());
		GlobalInventoryRuleService globalService =
				new GlobalInventoryRuleService(inventoryRuleGlobalMapper, messageSource);
		service = new InventoryRuleOverrideService(
				overrideMapper,
				overrideGoodsMapper,
				overrideDistributorMapper,
				inventoryRuleGlobalMapper,
				itemsMapper,
				distributorItemsMapper,
				distributorMapper,
				globalService,
				messageSource,
				saveDebounceGuard);
	}

	private static InventoryRuleOverride rule(long id, long version, boolean allItems) {
		InventoryRuleOverride rule = new InventoryRuleOverride();
		rule.setId(id);
		rule.setCompanyId(100L);
		rule.setIsAllItems(allItems);
		rule.setOnlineStoreEnabled(true);
		rule.setOnlineWarehouseEnabled(true);
		rule.setOnlinePriority(InventoryRuleGlobal.PRIORITY_WAREHOUSE_FIRST);
		rule.setOfflineStoreEnabled(true);
		rule.setOfflineWarehouseEnabled(false);
		rule.setConfigVersion(version);
		rule.setCreated(1795100000);
		rule.setUpdated(1795100900);
		return rule;
	}

	private static InventoryRuleOverrideGoods goodsRel(long ruleId, long goodsId) {
		InventoryRuleOverrideGoods rel = new InventoryRuleOverrideGoods();
		rel.setCompanyId(100L);
		rel.setRuleId(ruleId);
		rel.setGoodsId(goodsId);
		return rel;
	}

	private static Map<String, Object> baseInput() {
		Map<String, Object> input = new HashMap<>();
		input.put("name", "测试规则");
		input.put("online_store_enabled", true);
		input.put("online_warehouse_enabled", true);
		input.put("online_priority", "warehouse_first");
		input.put("offline_warehouse_enabled", false);
		input.put("distributor_ids", List.of(11L));
		input.put("goods_ids", List.of(501L));
		return input;
	}

	@Test
	@DisplayName("未命中覆盖规则返回全局值")
	void effective_noRule_returnsGlobalWithSource() {
		when(itemsMapper.selectOne(any())).thenReturn(null);
		when(overrideGoodsMapper.selectList(any())).thenReturn(List.of());
		when(overrideMapper.selectOne(any())).thenReturn(null);
		when(inventoryRuleGlobalMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> out = service.getEffectiveRule(100L, 11L, 1001L);

		assertEquals("global", out.get("rule_source"));
		assertNull(out.get("rule_id"));
	}

	@Test
	@DisplayName("SPU 命中：门店在规则内且产品关联存在")
	void effective_goodsAndDistributorInRule_returnsCustom() {
		Items sku = new Items();
		sku.setItemId(1001L);
		sku.setGoodsId(501L);
		when(itemsMapper.selectOne(any())).thenReturn(sku);
		when(overrideGoodsMapper.selectList(any())).thenReturn(List.of(goodsRel(5L, 501L)));
		when(overrideDistributorMapper.selectCount(any())).thenReturn(1L);
		when(overrideMapper.selectById(5L)).thenReturn(rule(5L, 3L, false));

		Map<String, Object> out = service.getEffectiveRule(100L, 11L, 1001L);

		assertEquals("custom", out.get("rule_source"));
		assertEquals(5L, out.get("rule_id"));
	}

	@Test
	@DisplayName("不同门店各配全部商品规则：按请求门店选规则，不误用全局库存")
	void effective_allItemsRules_selectsRuleForRequestedDistributor() {
		InventoryRuleOverride otherStore = rule(5L, 1L, true);
		InventoryRuleOverride requestedStore = rule(8L, 1L, true);
		requestedStore.setOnlineWarehouseEnabled(false);
		requestedStore.setOnlinePriority(null);
		InventoryRuleGlobal global = new InventoryRuleGlobal();
		global.setOnlineStoreEnabled(false);
		global.setOnlineWarehouseEnabled(true);
		when(inventoryRuleGlobalMapper.selectOne(any())).thenReturn(global);
		when(overrideDistributorMapper.selectCount(any())).thenReturn(0L);
		when(overrideDistributorMapper.selectList(any())).thenReturn(List.of(distRel(8L, 22L)));
		when(overrideMapper.selectOne(any())).thenAnswer(invocation -> {
			LambdaQueryWrapper<InventoryRuleOverride> query = invocation.getArgument(0);
			// 模拟按公司查询得到其它门店的第一条规则；只有先限制规则 ID 才会命中本店。
			String sql = query.getSqlSegment();
			return sql.contains("id IN (") && query.getParamNameValuePairs().containsValue(8L)
					? requestedStore : otherStore;
		});

		EffectiveSource source = service.getEffectiveSourceBatch(100L, 22L, List.of(1001L)).get(1001L);

		assertEquals(EffectiveSource.SOURCE_CUSTOM, source.source());
		assertTrue(source.storeEnabled());
		assertFalse(source.warehouseEnabled());
	}

	@Test
	@DisplayName("新建规则：写入门店与 SPU 关联")
	void save_create_insertsHeaderAndRels() {
		when(overrideMapper.selectList(any())).thenReturn(List.of());
		when(overrideMapper.selectCount(any())).thenReturn(0L);
		when(itemsMapper.selectCount(any())).thenReturn(0L);
		when(itemsMapper.selectList(any())).thenReturn(List.of(sku(1001L, 501L)));
		when(distributorItemsMapper.selectCount(any())).thenReturn(1L);
		when(overrideMapper.insert(any(InventoryRuleOverride.class)))
				.thenAnswer(inv -> {
					inv.getArgument(0, InventoryRuleOverride.class).setId(9L);
					return 1;
				});

		Map<String, Object> out = service.saveRule(100L, baseInput());

		assertEquals(false, out.get("deleted"));
		assertEquals(1L, out.get("config_version"));
		verify(overrideDistributorMapper, atLeastOnce()).insert(any(InventoryRuleOverrideDistributor.class));
		verify(overrideGoodsMapper, atLeastOnce()).insert(any(InventoryRuleOverrideGoods.class));
	}

	@Test
	void save_supplierGoodsCanHavePerProductInventoryRule() {
		Items supplier = sku(1001L, 501L);
		supplier.setSupplierItemId(723);
		when(overrideMapper.selectList(any())).thenReturn(List.of());
		when(overrideMapper.selectCount(any())).thenReturn(0L);
		when(itemsMapper.selectList(any())).thenReturn(List.of(supplier));
		when(distributorItemsMapper.selectCount(any())).thenReturn(1L);
		when(overrideMapper.insert(any(InventoryRuleOverride.class))).thenAnswer(invocation -> {
			invocation.getArgument(0, InventoryRuleOverride.class).setId(9L);
			return 1;
		});
		Map<String, Object> result = service.saveRule(100L, baseInput());
		assertEquals(false, result.get("deleted"));
		verify(overrideGoodsMapper, atLeastOnce()).insert(any(InventoryRuleOverrideGoods.class));
	}

	@Test
	@DisplayName("全商品：与其它规则门店不重叠 → 允许保存")
	void save_allItems_disjointDistributors_ok() {
		when(overrideMapper.selectList(any())).thenReturn(List.of(rule(8L, 1L, false)));
		when(overrideDistributorMapper.selectList(any())).thenReturn(List.of(distRel(8L, 22L)));
		when(overrideMapper.selectOne(any())).thenReturn(rule(6L, 2L, false));
		when(overrideMapper.update(isNull(), any())).thenReturn(1);

		Map<String, Object> input = baseInput();
		input.put("rule_id", 6L);
		input.put("config_version", 2L);
		input.put("is_all_items", true);
		input.put("goods_ids", List.of());
		input.put("distributor_ids", List.of(11L));

		Map<String, Object> out = service.saveRule(100L, input);
		assertEquals(false, out.get("deleted"));
	}

	@Test
	@DisplayName("全商品：与同门店其它规则 → 设置重复")
	void save_allItems_sameDistributor_rejected() {
		when(overrideMapper.selectList(any())).thenReturn(List.of(rule(8L, 1L, false)));
		when(overrideDistributorMapper.selectList(any())).thenReturn(List.of(distRel(8L, 11L)));
		when(overrideMapper.selectOne(any())).thenReturn(rule(6L, 2L, false));

		Map<String, Object> input = baseInput();
		input.put("rule_id", 6L);
		input.put("config_version", 2L);
		input.put("is_all_items", true);
		input.put("goods_ids", List.of());
		input.put("distributor_ids", List.of(11L));

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, input));
		assertEquals("设置重复", ex.getMessage());
	}

	@Test
	@DisplayName("部分商品：门店已有全商品规则 → 设置重复")
	void save_partial_conflictsAllItemsOnSameStore_rejected() {
		when(overrideMapper.selectList(any())).thenReturn(List.of(rule(8L, 1L, true)));
		when(overrideDistributorMapper.selectList(any())).thenReturn(List.of(distRel(8L, 11L)));
		when(itemsMapper.selectCount(any())).thenReturn(0L);
		when(itemsMapper.selectList(any())).thenReturn(List.of(sku(1001L, 501L)));
		when(distributorItemsMapper.selectCount(any())).thenReturn(1L);

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, baseInput()));
		assertEquals("设置重复", ex.getMessage());
	}

	@Test
	@DisplayName("隐式 (门店,SPU) 冲突 → 设置重复")
	void save_scopeConflict_rejected() {
		when(overrideMapper.selectList(any())).thenReturn(List.of(rule(8L, 1L, false)));
		when(overrideDistributorMapper.selectList(any())).thenReturn(List.of(distRel(8L, 11L)));
		when(overrideGoodsMapper.selectList(any())).thenReturn(List.of(goodsRel(8L, 501L)));
		when(itemsMapper.selectCount(any())).thenReturn(0L);
		when(itemsMapper.selectList(any())).thenReturn(List.of(sku(1001L, 501L)));
		when(distributorItemsMapper.selectCount(any())).thenReturn(1L);

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, baseInput()));
		assertEquals("设置重复", ex.getMessage());
	}

	@Test
	@DisplayName("全商品规则不可批量移出产品")
	void batchRemoveGoods_allItemsRule_rejected() {
		when(overrideMapper.selectAnyIdForCompanyUpdate(100L)).thenReturn(1L);
		when(overrideMapper.selectOne(any())).thenReturn(rule(5L, 2L, true));
		Map<String, Object> input = new HashMap<>();
		input.put("rule_id", 5L);
		input.put("config_version", 2L);
		input.put("goods_ids", List.of(501L));

		BadRequestException ex =
				assertThrows(
						BadRequestException.class, () -> service.batchRemoveRuleGoods(100L, input));
		assertTrue(ex.getMessage().contains("全部商品"));
	}

	@Test
	@DisplayName("批量移出产品后至少保留一个 SPU")
	void batchRemoveGoods_lastOne_rejected() {
		when(overrideMapper.selectAnyIdForCompanyUpdate(100L)).thenReturn(1L);
		when(overrideMapper.selectOne(any())).thenReturn(rule(5L, 2L, false));
		when(overrideGoodsMapper.selectCount(any())).thenReturn(1L);

		Map<String, Object> input = new HashMap<>();
		input.put("rule_id", 5L);
		input.put("config_version", 2L);
		input.put("goods_ids", List.of(501L));

		BadRequestException ex =
				assertThrows(BadRequestException.class, () -> service.batchRemoveRuleGoods(100L, input));
		assertTrue(ex.getMessage().contains("保留"));
	}

	@Test
	@DisplayName("批量移出门店后至少保留一家")
	void batchRemoveDistributors_lastOne_rejected() {
		when(overrideMapper.selectAnyIdForCompanyUpdate(100L)).thenReturn(1L);
		when(overrideMapper.selectOne(any())).thenReturn(rule(5L, 2L, false));
		when(overrideDistributorMapper.selectCount(any())).thenReturn(1L);

		Map<String, Object> input = new HashMap<>();
		input.put("rule_id", 5L);
		input.put("config_version", 2L);
		input.put("distributor_ids", List.of(11L));

		BadRequestException ex =
				assertThrows(
						BadRequestException.class, () -> service.batchRemoveRuleDistributors(100L, input));
		assertTrue(ex.getMessage().contains("保留"));
	}

	@Test
	@DisplayName("批量移出门店成功并升版本")
	void batchRemoveDistributors_ok() {
		when(overrideMapper.selectAnyIdForCompanyUpdate(100L)).thenReturn(1L);
		when(overrideMapper.selectOne(any())).thenReturn(rule(5L, 2L, false));
		when(overrideDistributorMapper.selectCount(any())).thenReturn(2L, 1L);
		when(overrideMapper.update(isNull(), any())).thenReturn(1);

		Map<String, Object> input = new HashMap<>();
		input.put("rule_id", 5L);
		input.put("config_version", 2L);
		input.put("distributor_ids", List.of(12L));

		Map<String, Object> out = service.batchRemoveRuleDistributors(100L, input);
		assertEquals(3L, out.get("config_version"));
		verify(overrideDistributorMapper).delete(any());
	}

	@Test
	@DisplayName("编辑移空 goods_ids → 删规则")
	void save_editRemoveGoods_deletesRule() {
		when(overrideMapper.selectList(any())).thenReturn(List.of(rule(5L, 2L, false)));
		when(overrideMapper.selectOne(any())).thenReturn(rule(5L, 2L, false));

		Map<String, Object> input = baseInput();
		input.put("rule_id", 5L);
		input.put("config_version", 2L);
		input.put("goods_ids", List.of());

		Map<String, Object> out = service.saveRule(100L, input);
		assertEquals(true, out.get("deleted"));
		verify(overrideMapper, atLeastOnce()).delete(any());
	}

	private static Items sku(long itemId, long goodsId) {
		Items i = new Items();
		i.setItemId(itemId);
		i.setGoodsId(goodsId);
		i.setSupplierItemId(0);
		return i;
	}

	private static InventoryRuleOverrideDistributor distRel(long ruleId, long distributorId) {
		InventoryRuleOverrideDistributor rel = new InventoryRuleOverrideDistributor();
		rel.setRuleId(ruleId);
		rel.setCompanyId(100L);
		rel.setDistributorId(distributorId);
		return rel;
	}
}