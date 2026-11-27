package cn.shopex.ecshopx.goods.service.inventoryrule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.distribution.domain.Distributor;
import cn.shopex.ecshopx.distribution.domain.DistributorItems;
import cn.shopex.ecshopx.distribution.mapper.DistributorItemsMapper;
import cn.shopex.ecshopx.distribution.mapper.DistributorMapper;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleGlobal;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleMigrateLog;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverride;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideDistributor;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleOverrideItem;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleGlobalMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleMigrateLogMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideDistributorMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideItemMapper;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleOverrideMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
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
import org.springframework.dao.DuplicateKeyException;

/** ECX-11192 / F-237：历史数据迁移（路线A 忠实迁移 + 留痕 + 幂等）。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InventoryRuleMigrateServiceTest {

	@Mock
	private InventoryRuleGlobalMapper inventoryRuleGlobalMapper;

	@Mock
	private InventoryRuleOverrideMapper overrideMapper;

	@Mock
	private InventoryRuleOverrideItemMapper overrideItemMapper;

	@Mock
	private InventoryRuleOverrideDistributorMapper overrideDistributorMapper;

	@Mock
	private InventoryRuleMigrateLogMapper migrateLogMapper;

	@Mock
	private DistributorMapper distributorMapper;

	@Mock
	private DistributorItemsMapper distributorItemsMapper;

	private InventoryRuleMigrateService service;

	@BeforeAll
	static void initTableInfo() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, InventoryRuleGlobal.class);
		TableInfoHelper.initTableInfo(assistant, InventoryRuleOverride.class);
		TableInfoHelper.initTableInfo(assistant, InventoryRuleOverrideItem.class);
		TableInfoHelper.initTableInfo(assistant, InventoryRuleOverrideDistributor.class);
		TableInfoHelper.initTableInfo(assistant, InventoryRuleMigrateLog.class);
		TableInfoHelper.initTableInfo(assistant, Distributor.class);
		TableInfoHelper.initTableInfo(assistant, DistributorItems.class);
	}

	@BeforeEach
	void setUp() {
		service = new InventoryRuleMigrateService(
				inventoryRuleGlobalMapper,
				overrideMapper,
				overrideItemMapper,
				overrideDistributorMapper,
				migrateLogMapper,
				distributorMapper,
				distributorItemsMapper);
		when(overrideDistributorMapper.selectCount(any())).thenReturn(0L);
	}

	private static DistributorItems di(long distributorId, long itemId, boolean totalStore) {
		DistributorItems row = new DistributorItems();
		row.setCompanyId(100L);
		row.setDistributorId(distributorId);
		row.setItemId(itemId);
		row.setIsTotalStore(totalStore);
		return row;
	}

	private static Distributor distributor(long id, boolean warehouseOn) {
		return distributor(id, warehouseOn, "true");
	}

	private static Distributor distributor(long id, boolean warehouseOn, String isValid) {
		Distributor d = new Distributor();
		d.setDistributorId(id);
		d.setCompanyId(100L);
		d.setName("测试店" + id);
		d.setIsValid(isValid);
		d.setIsPlatformStoreBuy(warehouseOn);
		return d;
	}

	@Test
	@DisplayName("AC-002：门店库存商品 → 覆盖规则（线上门店开/仓库关）+ 全局默认（线上仓库开/线下门店开）")
	void migrate_createsGlobalAndOverride() {
		when(distributorMapper.selectList(any())).thenReturn(List.of(distributor(11L, false)));
		when(distributorItemsMapper.selectList(any()))
				.thenReturn(List.of(di(11L, 1001L, false), di(11L, 1002L, true)));
		when(distributorMapper.selectById(11L)).thenReturn(distributor(11L, false));
		when(inventoryRuleGlobalMapper.selectOne(any())).thenReturn(null);
		when(inventoryRuleGlobalMapper.insert(any(InventoryRuleGlobal.class)))
				.thenAnswer(inv -> {
					inv.getArgument(0, InventoryRuleGlobal.class).setId(7L);
					return 1;
				});
		when(overrideMapper.selectOne(any())).thenReturn(null);
		when(overrideMapper.insert(any(InventoryRuleOverride.class)))
				.thenAnswer(inv -> {
					inv.getArgument(0, InventoryRuleOverride.class).setId(9L);
					return 1;
				});

		InventoryRuleMigrateLog out = service.migrateCompany(100L);

		assertEquals("success", out.getStatus());
		assertEquals(7L, out.getGlobalRuleId());
		ArgumentCaptor<InventoryRuleGlobal> gCap = ArgumentCaptor.forClass(InventoryRuleGlobal.class);
		verify(inventoryRuleGlobalMapper).insert(gCap.capture());
		// 迁移默认值：线上仓库开、线下门店开
		assertEquals(false, gCap.getValue().getOnlineStoreEnabled());
		assertEquals(true, gCap.getValue().getOnlineWarehouseEnabled());
		assertEquals(true, gCap.getValue().getOfflineStoreEnabled());
		assertEquals(false, gCap.getValue().getOfflineWarehouseEnabled());
		// 门店库存商品 → 覆盖规则（线上门店开/仓库关）+ 名称 + 门店关联
		ArgumentCaptor<InventoryRuleOverride> oCap = ArgumentCaptor.forClass(InventoryRuleOverride.class);
		verify(overrideMapper).insert(oCap.capture());
		assertEquals(true, oCap.getValue().getOnlineStoreEnabled());
		assertEquals(false, oCap.getValue().getOnlineWarehouseEnabled());
		assertEquals("测试店11-门店库存", oCap.getValue().getName());
		verify(overrideDistributorMapper).insert(any(InventoryRuleOverrideDistributor.class));
		// 覆盖规则商品对：仅 is_total_store=false 的 1001
		ArgumentCaptor<InventoryRuleOverrideItem> iCap = ArgumentCaptor.forClass(InventoryRuleOverrideItem.class);
		verify(overrideItemMapper, atLeastOnce()).insert(iCap.capture());
		assertEquals(11L, iCap.getValue().getDistributorId());
		assertEquals(1001L, iCap.getValue().getItemId());
	}

	@Test
	@DisplayName("仓库开关开启的门店：整店商品生成线下仓库开覆盖规则，名称为「店名-仓库」")
	void migrate_warehouseOnDistributor_generatesOfflineWarehouseOverride() {
		when(distributorMapper.selectList(any())).thenReturn(List.of(distributor(11L, true)));
		when(distributorItemsMapper.selectList(any())).thenReturn(List.of(di(11L, 1001L, true)));
		when(distributorMapper.selectById(11L)).thenReturn(distributor(11L, true));
		when(inventoryRuleGlobalMapper.selectOne(any())).thenReturn(null);
		when(inventoryRuleGlobalMapper.insert(any(InventoryRuleGlobal.class)))
				.thenAnswer(inv -> {
					inv.getArgument(0, InventoryRuleGlobal.class).setId(7L);
					return 1;
				});
		when(overrideMapper.selectOne(any())).thenReturn(null);
		when(overrideMapper.insert(any(InventoryRuleOverride.class)))
				.thenAnswer(inv -> {
					inv.getArgument(0, InventoryRuleOverride.class).setId(9L);
					return 1;
				});

		InventoryRuleMigrateLog out = service.migrateCompany(100L);

		assertEquals("success", out.getStatus());
		ArgumentCaptor<InventoryRuleOverride> oCap = ArgumentCaptor.forClass(InventoryRuleOverride.class);
		verify(overrideMapper).insert(oCap.capture());
		assertEquals(true, oCap.getValue().getOfflineWarehouseEnabled());
		assertEquals("测试店11-仓库", oCap.getValue().getName());
	}

	@Test
	@DisplayName("撤店/无效门店的历史行跳过（AC-003 不阻断）")
	void migrate_invalidDistributor_skipped() {
		when(distributorMapper.selectList(any())).thenReturn(List.of(distributor(12L, false, "false")));
		when(distributorItemsMapper.selectList(any())).thenReturn(List.of(di(12L, 1001L, false)));
		when(inventoryRuleGlobalMapper.selectOne(any())).thenReturn(null);
		when(overrideMapper.selectOne(any())).thenReturn(null);
		when(overrideMapper.insert(any(InventoryRuleOverride.class)))
				.thenAnswer(inv -> {
					inv.getArgument(0, InventoryRuleOverride.class).setId(9L);
					return 1;
				});

		InventoryRuleMigrateLog out = service.migrateCompany(100L);

		assertEquals("success", out.getStatus());
		assertEquals(1, out.getSkippedCount());
		verify(overrideMapper, never()).insert(any(InventoryRuleOverride.class));
	}

	@Test
	@DisplayName("重复执行幂等：已有成功留痕直接返回，并补齐展示字段")
	void migrate_idempotent() {
		InventoryRuleMigrateLog existing = new InventoryRuleMigrateLog();
		existing.setCompanyId(100L);
		existing.setStatus("success");
		existing.setGlobalRuleId(9L);
		when(migrateLogMapper.selectOne(any())).thenReturn(existing);
		when(overrideMapper.selectList(any())).thenReturn(List.of());

		InventoryRuleMigrateLog out = service.migrateCompany(100L);

		assertEquals("success", out.getStatus());
		assertEquals(9L, out.getGlobalRuleId());
		verify(overrideMapper, never()).insert(any(InventoryRuleOverride.class));
		verify(inventoryRuleGlobalMapper, never()).insert(any(InventoryRuleGlobal.class));
		verify(overrideMapper).selectList(any());
	}

	@Test
	@DisplayName("AC-003：同（门店，商品）对已被占用 → 跳过该对不阻断")
	void migrate_pairConflict_skips() {
		when(distributorMapper.selectList(any())).thenReturn(List.of(distributor(11L, false)));
		when(distributorItemsMapper.selectList(any()))
				.thenReturn(List.of(di(11L, 1001L, false)));
		when(distributorMapper.selectById(11L)).thenReturn(distributor(11L, false));
		when(inventoryRuleGlobalMapper.selectOne(any())).thenReturn(null);
		when(overrideMapper.selectOne(any())).thenReturn(null);
		when(overrideMapper.insert(any(InventoryRuleOverride.class)))
				.thenAnswer(inv -> {
					inv.getArgument(0, InventoryRuleOverride.class).setId(9L);
					return 1;
				});
		when(overrideItemMapper.insert(any(InventoryRuleOverrideItem.class)))
				.thenThrow(new DuplicateKeyException("uk"));

		InventoryRuleMigrateLog out = service.migrateCompany(100L);

		// 配对跳过是预期行为（AC-003 口径），不视为 partial；留痕 skipped 计数
		assertEquals("success", out.getStatus());
		assertEquals(1, out.getSkippedCount());
	}

	@Test
	@DisplayName("规则名生成：门店库存 / 门店库存+仓库 / 仓库")
	void buildRuleName_templates() {
		assertEquals("户外-门店库存", InventoryRuleMigrateService.buildRuleName("户外", true, false));
		assertEquals("户外-门店库存+仓库", InventoryRuleMigrateService.buildRuleName("户外", true, true));
		assertEquals("户外-仓库", InventoryRuleMigrateService.buildRuleName("户外", false, true));
		assertEquals("门店-门店库存", InventoryRuleMigrateService.buildRuleName("  ", true, false));
	}
}
