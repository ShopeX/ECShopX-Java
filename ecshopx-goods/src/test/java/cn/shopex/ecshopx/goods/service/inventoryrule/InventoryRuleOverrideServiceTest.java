package cn.shopex.ecshopx.goods.service.inventoryrule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.goods.domain.Items;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleGlobal;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverride;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideDistributor;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideItem;
import cn.shopex.ecshopx.goods.mapper.ItemsMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleGlobalMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideDistributorMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideItemMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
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

/** ECX-11185 / F-233：门店+商品库存覆盖规则与商品唯一校验。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InventoryRuleOverrideServiceTest {

	@Mock
	private InventoryRuleOverrideMapper overrideMapper;

	@Mock
	private InventoryRuleOverrideItemMapper overrideItemMapper;

	@Mock
	private InventoryRuleOverrideDistributorMapper overrideDistributorMapper;

	@Mock
	private InventoryRuleGlobalMapper inventoryRuleGlobalMapper;

	@Mock
	private ItemsMapper itemsMapper;

	@Mock
	private DistributorItemsMapper distributorItemsMapper;

	private final StaticMessageSource messageSource = new StaticMessageSource();

	private InventoryRuleOverrideService service;

	@BeforeAll
	static void initTableInfo() {
		// Lambda 包装器需要实体 lambda 缓存（纯 Mockito 单测无 Spring 容器）
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, InventoryRuleOverride.class);
		TableInfoHelper.initTableInfo(assistant, InventoryRuleOverrideItem.class);
		TableInfoHelper.initTableInfo(assistant, InventoryRuleOverrideDistributor.class);
		TableInfoHelper.initTableInfo(assistant, InventoryRuleGlobal.class);
		TableInfoHelper.initTableInfo(assistant, Items.class);
		TableInfoHelper.initTableInfo(assistant, DistributorItems.class);
	}

	@BeforeEach
	void setUp() {
		GlobalInventoryRuleService globalService =
				new GlobalInventoryRuleService(inventoryRuleGlobalMapper, messageSource);
		service = new InventoryRuleOverrideService(
				overrideMapper,
				overrideItemMapper,
				overrideDistributorMapper,
				inventoryRuleGlobalMapper,
				itemsMapper,
				distributorItemsMapper,
				globalService,
				messageSource);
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

	private static InventoryRuleOverrideItem itemRel(long ruleId, long distributorId, long itemId) {
		InventoryRuleOverrideItem rel = new InventoryRuleOverrideItem();
		rel.setCompanyId(100L);
		rel.setRuleId(ruleId);
		rel.setDistributorId(distributorId);
		rel.setItemId(itemId);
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
		input.put("item_ids", List.of(1001L));
		return input;
	}

	@Test
	@DisplayName("AC-001：未命中覆盖规则返回全局值且来源为全局")
	void effective_noRule_returnsGlobalWithSource() {
		when(overrideItemMapper.selectOne(any())).thenReturn(null);
		when(overrideMapper.selectOne(any())).thenReturn(null);
		when(inventoryRuleGlobalMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> out = service.getEffectiveRule(100L, 11L, 1001L);

		assertEquals("global", out.get("rule_source"));
		assertNull(out.get("rule_id"));
		assertEquals(true, out.get("online_store_enabled"));
		assertEquals(false, out.get("online_warehouse_enabled"));
		assertEquals(false, out.get("is_custom"));
	}

	@Test
	@DisplayName("命中覆盖规则（商品在规则内且门店在规则内）返回 custom")
	void effective_itemAndDistributorInRule_returnsCustom() {
		when(overrideItemMapper.selectOne(any())).thenReturn(itemRel(5L, 11L, 1001L));
		when(overrideDistributorMapper.selectCount(any())).thenReturn(1L);
		when(overrideMapper.selectById(5L)).thenReturn(rule(5L, 3L, false));

		Map<String, Object> out = service.getEffectiveRule(100L, 11L, 1001L);

		assertEquals("custom", out.get("rule_source"));
		assertEquals(5L, out.get("rule_id"));
		assertEquals(InventoryRuleGlobal.PRIORITY_WAREHOUSE_FIRST, out.get("online_priority"));
		assertEquals(3L, out.get("config_version"));
	}

	@Test
	@DisplayName("ECX-11192 路线A：三键直查，其他门店的同商品不命中 → 回退全局")
	void effective_itemInRuleButDistributorNot_fallsBackToGlobal() {
		when(overrideItemMapper.selectOne(any())).thenReturn(null);
		when(overrideMapper.selectOne(any())).thenReturn(null);
		when(inventoryRuleGlobalMapper.selectOne(any())).thenReturn(null);

		Map<String, Object> out = service.getEffectiveRule(100L, 99L, 1001L);

		assertEquals("global", out.get("rule_source"));
	}

	@Test
	@DisplayName("全部商品规则 + 门店在规则内 → 命中 custom")
	void effective_allItemsRuleAndDistributorInRule_returnsCustom() {
		when(overrideItemMapper.selectOne(any())).thenReturn(null);
		when(overrideMapper.selectOne(any())).thenReturn(rule(7L, 1L, true));
		when(overrideDistributorMapper.selectCount(any())).thenReturn(1L);

		Map<String, Object> out = service.getEffectiveRule(100L, 11L, 1001L);

		assertEquals("custom", out.get("rule_source"));
		assertEquals(7L, out.get("rule_id"));
		assertEquals(true, out.get("is_all_items"));
	}

	@Test
	@DisplayName("新建商品规则：写入规则头与商品/门店关联，version=1")
	void save_createItemBased_insertsHeaderAndRels() {
		when(overrideMapper.selectCount(any())).thenReturn(0L);
		when(itemsMapper.selectList(any())).thenReturn(List.of());
		when(distributorItemsMapper.selectCount(any())).thenReturn(1L);
		when(overrideItemMapper.selectCount(any())).thenReturn(0L);
		when(overrideMapper.insert(any(InventoryRuleOverride.class)))
				.thenAnswer(inv -> {
					inv.getArgument(0, InventoryRuleOverride.class).setId(9L);
					return 1;
				});

		Map<String, Object> out = service.saveRule(100L, baseInput());

		assertEquals(false, out.get("deleted"));
		assertEquals(1L, out.get("config_version"));
		ArgumentCaptor<InventoryRuleOverride> captor = ArgumentCaptor.forClass(InventoryRuleOverride.class);
		verify(overrideMapper).insert(captor.capture());
		assertEquals(false, captor.getValue().getIsAllItems());
		assertEquals("测试规则", captor.getValue().getName());
		verify(overrideDistributorMapper, atLeastOnce()).insert(any(InventoryRuleOverrideDistributor.class));
		verify(overrideItemMapper, atLeastOnce()).insert(any(InventoryRuleOverrideItem.class));
	}

	@Test
	@DisplayName("AC-004：已有覆盖规则时新建全部商品规则 → 设置重复")
	void save_createAllItems_withExistingRules_rejected() {
		when(overrideMapper.selectCount(any())).thenReturn(2L);

		Map<String, Object> input = baseInput();
		input.put("is_all_items", true);
		input.put("item_ids", List.of());

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, input));

		assertEquals("设置重复", ex.getMessage());
		verify(overrideMapper, never()).insert(any(InventoryRuleOverride.class));
	}

	@Test
	@DisplayName("无已有规则时新建全部商品规则：不写商品关联")
	void save_createAllItems_noOtherRules_ok() {
		when(overrideMapper.selectCount(any())).thenReturn(0L);
		when(overrideMapper.insert(any(InventoryRuleOverride.class)))
				.thenAnswer(inv -> {
					inv.getArgument(0, InventoryRuleOverride.class).setId(9L);
					return 1;
				});

		Map<String, Object> input = baseInput();
		input.put("is_all_items", true);
		input.put("item_ids", List.of());

		Map<String, Object> out = service.saveRule(100L, input);

		assertEquals(1L, out.get("config_version"));
		verify(overrideItemMapper, never()).insert(any(InventoryRuleOverrideItem.class));
		verify(overrideDistributorMapper, atLeastOnce()).insert(any(InventoryRuleOverrideDistributor.class));
	}

	@Test
	@DisplayName("ECX-11192 路线A：AC-003 同门店同商品已归属其他规则 → 设置重复")
	void save_createItemOwnedByOtherRule_rejected() {
		when(itemsMapper.selectList(any())).thenReturn(List.of());
		when(distributorItemsMapper.selectCount(any())).thenReturn(1L);
		when(overrideItemMapper.selectCount(any())).thenReturn(1L);

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, baseInput()));

		assertEquals("设置重复", ex.getMessage());
	}

	@Test
	@DisplayName("未指定商品（新建）→ 拒绝")
	void save_createEmptyItems_rejected() {
		Map<String, Object> input = baseInput();
		input.put("item_ids", List.of());

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, input));

		assertEquals("请至少选择一个商品", ex.getMessage());
	}

	@Test
	@DisplayName("未指定门店 → 拒绝")
	void save_createEmptyDistributors_rejected() {
		Map<String, Object> input = baseInput();
		input.put("distributor_ids", List.of());

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, input));

		assertEquals("请至少选择一个门店", ex.getMessage());
	}

	@Test
	@DisplayName("供应商商品（supplier_item_id>0）→ 拒绝")
	void save_createSupplierItem_rejected() {
		Items supplierItem = new Items();
		supplierItem.setItemId(1001L);
		supplierItem.setSupplierItemId(88);
		when(itemsMapper.selectList(any())).thenReturn(List.of(supplierItem));

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, baseInput()));

		assertEquals("供应商商品不支持设置库存规则", ex.getMessage());
	}

	@Test
	@DisplayName("商品未同步到所选门店（对数不足）→ 拒绝")
	void save_createItemNotSynced_rejected() {
		when(itemsMapper.selectList(any())).thenReturn(List.of());
		when(distributorItemsMapper.selectCount(any())).thenReturn(0L);

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, baseInput()));

		assertEquals("商品未同步到店铺，无法加入规则", ex.getMessage());
	}

	@Test
	@DisplayName("AC-007：编辑版本不一致 → 提示刷新且不写入")
	void save_editVersionMismatch_rejected() {
		when(overrideMapper.selectOne(any())).thenReturn(rule(5L, 3L, false));

		Map<String, Object> input = baseInput();
		input.put("rule_id", 5L);
		input.put("config_version", 2L);

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, input));

		assertEquals("库存规则已被他人修改，请刷新后重试", ex.getMessage());
		verify(overrideMapper, never()).update(isNull(), any());
	}

	@Test
	@DisplayName("编辑版本匹配：乐观锁更新并整体替换关联，version+1")
	void save_editVersionMatch_updatesAndReplacesRels() {
		when(overrideMapper.selectOne(any())).thenReturn(rule(5L, 2L, false));
		when(itemsMapper.selectList(any())).thenReturn(List.of());
		when(distributorItemsMapper.selectCount(any())).thenReturn(4L);
		when(overrideItemMapper.selectCount(any())).thenReturn(0L);
		when(overrideMapper.update(isNull(), any())).thenReturn(1);

		Map<String, Object> input = baseInput();
		input.put("rule_id", 5L);
		input.put("config_version", "2");
		input.put("distributor_ids", List.of(11L, 12L));
		input.put("item_ids", List.of(1001L, 1002L));

		Map<String, Object> out = service.saveRule(100L, input);

		assertEquals(3L, out.get("config_version"));
		verify(overrideItemMapper, atLeastOnce()).delete(any());
		verify(overrideDistributorMapper, atLeastOnce()).delete(any());
	}

	@Test
	@DisplayName("AC-006：编辑把商品移空 → 删除整条规则（恢复全局终态）")
	void save_editRemoveLastItem_deletesRule() {
		when(overrideMapper.selectOne(any())).thenReturn(rule(5L, 2L, false));

		Map<String, Object> input = baseInput();
		input.put("rule_id", 5L);
		input.put("config_version", 2L);
		input.put("item_ids", List.of());

		Map<String, Object> out = service.saveRule(100L, input);

		assertEquals(true, out.get("deleted"));
		verify(overrideItemMapper, atLeastOnce()).delete(any());
		verify(overrideDistributorMapper, atLeastOnce()).delete(any());
		verify(overrideMapper, atLeastOnce()).delete(any());
		verify(overrideMapper, never()).update(isNull(), any());
	}

	@Test
	@DisplayName("AC-006：整条删除规则 → 关联一并删除")
	void deleteRule_deletesHeaderAndRels() {
		when(overrideMapper.selectOne(any())).thenReturn(rule(5L, 2L, false));

		Map<String, Object> out = service.deleteRule(100L, 5L);

		assertEquals(true, out.get("deleted"));
		verify(overrideItemMapper, atLeastOnce()).delete(any());
		verify(overrideDistributorMapper, atLeastOnce()).delete(any());
		verify(overrideMapper, atLeastOnce()).delete(any());
	}

	@Test
	@DisplayName("乐观锁竞态：update 命中 0 行按版本冲突处理")
	void save_editUpdateRaceRowsZero_conflict() {
		when(overrideMapper.selectOne(any())).thenReturn(rule(5L, 2L, false));
		when(itemsMapper.selectList(any())).thenReturn(List.of());
		when(distributorItemsMapper.selectCount(any())).thenReturn(1L);
		when(overrideItemMapper.selectCount(any())).thenReturn(0L);
		when(overrideMapper.update(isNull(), any())).thenReturn(0);

		Map<String, Object> input = baseInput();
		input.put("rule_id", 5L);
		input.put("config_version", 2L);

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, input));

		assertEquals("库存规则已被他人修改，请刷新后重试", ex.getMessage());
	}

	@Test
	@DisplayName("并发首保存命中商品唯一键 → 按设置重复口径")
	void save_createDuplicateKey_rejectedAsItemConflict() {
		when(overrideMapper.selectCount(any())).thenReturn(0L);
		when(itemsMapper.selectList(any())).thenReturn(List.of());
		when(distributorItemsMapper.selectCount(any())).thenReturn(1L);
		when(overrideItemMapper.selectCount(any())).thenReturn(0L);
		when(overrideMapper.insert(any(InventoryRuleOverride.class)))
				.thenAnswer(inv -> {
					inv.getArgument(0, InventoryRuleOverride.class).setId(9L);
					return 1;
				});
		when(overrideDistributorMapper.insert(any(InventoryRuleOverrideDistributor.class))).thenReturn(1);
		when(overrideItemMapper.insert(any(InventoryRuleOverrideItem.class)))
				.thenThrow(new DuplicateKeyException("uk"));

		BadRequestException ex = assertThrows(BadRequestException.class, () -> service.saveRule(100L, baseInput()));

		assertEquals("设置重复", ex.getMessage());
		assertTrue(ex.getMessage().contains("设置"));
	}
}
