package cn.shopex.ecshopx.goods.service.inventoryrule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleGlobal;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleGlobalMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.HashMap;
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
import org.springframework.context.support.StaticMessageSource;
import org.springframework.dao.DuplicateKeyException;

/** ECX-11183 / F-232：全局库存规则读写与版本幂等。 */
@ExtendWith(MockitoExtension.class)
class GlobalInventoryRuleServiceTest {

	@Mock
	private InventoryRuleGlobalMapper mapper;

	private final StaticMessageSource messageSource = new StaticMessageSource();

	private GlobalInventoryRuleService service;

	@BeforeAll
	static void initTableInfo() {
		// LambdaUpdateWrapper 需要实体 lambda 缓存（纯 Mockito 单测无 Spring 容器）
		TableInfoHelper.initTableInfo(
				new MapperBuilderAssistant(new MybatisConfiguration(), ""), InventoryRuleGlobal.class);
	}

	@BeforeEach
	void setUp() {
		service = new GlobalInventoryRuleService(mapper, messageSource);
	}

	private static InventoryRuleGlobal row(long version) {
		InventoryRuleGlobal row = new InventoryRuleGlobal();
		row.setCompanyId(100L);
		row.setOnlineStoreEnabled(true);
		row.setOnlineWarehouseEnabled(true);
		row.setOnlinePriority(InventoryRuleGlobal.PRIORITY_WAREHOUSE_FIRST);
		row.setOfflineStoreEnabled(true);
		row.setOfflineWarehouseEnabled(true);
		row.setOfflinePriority(InventoryRuleGlobal.PRIORITY_STORE_FIRST);
		row.setConfigVersion(version);
		row.setCreated(1763500000);
		row.setUpdated(1763500900);
		return row;
	}

	@Test
	@DisplayName("AC-001：无规则返回 PRD 默认值并标记未自定义")
	void get_noRow_returnsDefaultsAndNotCustom() {
		when(mapper.selectOne(any())).thenReturn(null);

		Map<String, Object> out = service.getGlobalRule(100L);

		assertEquals(true, out.get("online_store_enabled"));
		assertEquals(false, out.get("online_warehouse_enabled"));
		assertEquals(InventoryRuleGlobal.PRIORITY_STORE_FIRST, out.get("online_priority"));
		assertEquals(true, out.get("offline_store_enabled"));
		assertEquals(false, out.get("offline_warehouse_enabled"));
		assertEquals(InventoryRuleGlobal.PRIORITY_STORE_FIRST, out.get("offline_priority"));
		assertEquals(false, out.get("is_custom"));
		assertEquals(1L, out.get("config_version"));
		assertNull(out.get("updated"));
	}

	@Test
	@DisplayName("有规则返回库内值并标记自定义")
	void get_rowExists_returnsDbValuesAndCustom() {
		when(mapper.selectOne(any())).thenReturn(row(3L));

		Map<String, Object> out = service.getGlobalRule(100L);

		assertEquals(true, out.get("is_custom"));
		assertEquals(InventoryRuleGlobal.PRIORITY_WAREHOUSE_FIRST, out.get("online_priority"));
		assertEquals(3L, out.get("config_version"));
		assertEquals(1763500900, out.get("updated"));
	}

	@Test
	@DisplayName("AC-005：读取异常直接向上抛出，不用默认值掩盖")
	void get_mapperThrows_propagatesWithoutDefaultMasking() {
		when(mapper.selectOne(any())).thenThrow(new RuntimeException("db down"));

		assertThrows(RuntimeException.class, () -> service.getGlobalRule(100L));
	}

	@Test
	@DisplayName("首保存插入 version=1；AC-004 线下门店强制开启；单来源清空线上优先级")
	void save_noRow_insertsVersionOneWithForcedOfflineStore() {
		when(mapper.selectOne(any())).thenReturn(null);
		Map<String, Object> input = new HashMap<>();
		input.put("online_store_enabled", true);
		input.put("online_warehouse_enabled", false);
		input.put("online_priority", InventoryRuleGlobal.PRIORITY_WAREHOUSE_FIRST);
		input.put("offline_store_enabled", false);
		input.put("offline_warehouse_enabled", true);

		Map<String, Object> out = service.saveGlobalRule(100L, input);

		ArgumentCaptor<InventoryRuleGlobal> captor = ArgumentCaptor.forClass(InventoryRuleGlobal.class);
		verify(mapper).insert(captor.capture());
		InventoryRuleGlobal saved = captor.getValue();
		assertEquals(1L, saved.getConfigVersion());
		assertEquals(true, saved.getOfflineStoreEnabled());
		assertEquals(true, saved.getOfflineWarehouseEnabled());
		assertEquals(InventoryRuleGlobal.PRIORITY_STORE_FIRST, saved.getOfflinePriority());
		assertNull(saved.getOnlinePriority());
		assertEquals(1L, out.get("config_version"));
		assertEquals(true, out.get("is_custom"));
	}

	@Test
	@DisplayName("AC-002：线上未选任何来源阻止保存")
	void save_noOnlineSource_rejected() {
		Map<String, Object> input = new HashMap<>();
		input.put("online_store_enabled", false);
		input.put("online_warehouse_enabled", false);

		BadRequestException ex =
				assertThrows(BadRequestException.class, () -> service.saveGlobalRule(100L, input));

		assertEquals("线上渠道至少选择一种库存来源", ex.getMessage());
		verify(mapper, never()).insert(any(InventoryRuleGlobal.class));
	}

	@Test
	@DisplayName("AC-003：双来源未选优先级阻止保存")
	void save_dualSourceWithoutPriority_rejected() {
		Map<String, Object> input = new HashMap<>();
		input.put("online_store_enabled", true);
		input.put("online_warehouse_enabled", true);

		BadRequestException ex =
				assertThrows(BadRequestException.class, () -> service.saveGlobalRule(100L, input));

		assertEquals("线上同时开启门店与仓库库存时，必须选择扣减优先级", ex.getMessage());
	}

	@Test
	@DisplayName("AC-003：双来源仓库优先可保存")
	void save_dualSourceWarehousePriority_saved() {
		when(mapper.selectOne(any())).thenReturn(null);
		Map<String, Object> input = new HashMap<>();
		input.put("online_store_enabled", true);
		input.put("online_warehouse_enabled", true);
		input.put("online_priority", InventoryRuleGlobal.PRIORITY_WAREHOUSE_FIRST);

		service.saveGlobalRule(100L, input);

		ArgumentCaptor<InventoryRuleGlobal> captor = ArgumentCaptor.forClass(InventoryRuleGlobal.class);
		verify(mapper).insert(captor.capture());
		assertEquals(InventoryRuleGlobal.PRIORITY_WAREHOUSE_FIRST, captor.getValue().getOnlinePriority());
	}

	@Test
	@DisplayName("双来源优先级非法取值拒绝保存")
	void save_dualSourceInvalidPriority_rejected() {
		Map<String, Object> input = new HashMap<>();
		input.put("online_store_enabled", true);
		input.put("online_warehouse_enabled", true);
		input.put("online_priority", "shop_first");

		BadRequestException ex =
				assertThrows(BadRequestException.class, () -> service.saveGlobalRule(100L, input));

		assertEquals("线上库存扣减优先级无效", ex.getMessage());
	}

	@Test
	@DisplayName("并发保存版本不一致：保留服务端最新规则并提示刷新")
	void save_versionMismatch_keepsServerLatestAndRejects() {
		when(mapper.selectOne(any())).thenReturn(row(3L));
		Map<String, Object> input = new HashMap<>();
		input.put("online_store_enabled", true);
		input.put("online_warehouse_enabled", true);
		input.put("online_priority", InventoryRuleGlobal.PRIORITY_STORE_FIRST);
		input.put("config_version", 2L);

		BadRequestException ex =
				assertThrows(BadRequestException.class, () -> service.saveGlobalRule(100L, input));

		assertEquals("库存规则已被他人修改，请刷新后重试", ex.getMessage());
		verify(mapper, never()).update(isNull(), any());
	}

	@Test
	@DisplayName("版本匹配更新成功并返回新版本")
	void save_versionMatch_updatesAndBumpsVersion() {
		when(mapper.selectOne(any())).thenReturn(row(2L));
		when(mapper.update(isNull(), any())).thenReturn(1);
		Map<String, Object> input = new HashMap<>();
		input.put("online_store_enabled", true);
		input.put("online_warehouse_enabled", false);
		input.put("offline_warehouse_enabled", true);
		input.put("config_version", "2");

		Map<String, Object> out = service.saveGlobalRule(100L, input);

		assertEquals(3L, out.get("config_version"));
		assertEquals(true, out.get("result"));
	}

	@Test
	@DisplayName("乐观锁竞态 update 命中 0 行按版本冲突处理")
	void save_updateRaceRowsZero_conflict() {
		when(mapper.selectOne(any())).thenReturn(row(2L));
		when(mapper.update(isNull(), any())).thenReturn(0);
		Map<String, Object> input = new HashMap<>();
		input.put("online_store_enabled", true);
		input.put("online_warehouse_enabled", false);
		input.put("config_version", 2L);

		BadRequestException ex =
				assertThrows(BadRequestException.class, () -> service.saveGlobalRule(100L, input));

		assertEquals("库存规则已被他人修改，请刷新后重试", ex.getMessage());
	}

	@Test
	@DisplayName("更新缺少 config_version 拒绝保存")
	void save_updateMissingConfigVersion_rejected() {
		when(mapper.selectOne(any())).thenReturn(row(2L));
		Map<String, Object> input = new HashMap<>();
		input.put("online_store_enabled", true);
		input.put("online_warehouse_enabled", false);

		BadRequestException ex =
				assertThrows(BadRequestException.class, () -> service.saveGlobalRule(100L, input));

		assertEquals("缺少库存规则版本，请刷新后重试", ex.getMessage());
		verify(mapper, never()).update(isNull(), any());
	}

	@Test
	@DisplayName("并发首保存命中唯一键：按冲突口径提示，不产生多条生效规则")
	void save_insertRaceDuplicateKey_conflict() {
		when(mapper.selectOne(any())).thenReturn(null);
		when(mapper.insert(any(InventoryRuleGlobal.class))).thenThrow(new DuplicateKeyException("uk"));
		Map<String, Object> input = new HashMap<>();
		input.put("online_store_enabled", true);
		input.put("online_warehouse_enabled", false);

		BadRequestException ex =
				assertThrows(BadRequestException.class, () -> service.saveGlobalRule(100L, input));

		assertEquals("库存规则已被他人修改，请刷新后重试", ex.getMessage());
		assertTrue(ex.getMessage().contains("刷新"));
	}
}
