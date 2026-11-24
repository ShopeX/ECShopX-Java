package cn.shopex.ecshopx.goods.service.inventoryrule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** ECX-11195 / F-238 AC-004：结构化失败与覆盖计数日志字段。 */
class InventoryRuleObservabilityTest {

	@Test
	@DisplayName("规则读取失败日志含店铺/渠道/来源/事件")
	void ruleReadFail_fields() {
		List<Map<String, Object>> captured = new ArrayList<>();
		InventoryRuleObservability obs = new InventoryRuleObservability(captured::add);

		obs.ruleReadFail(100L, "admin", "global", "db_error");

		assertEquals(1, captured.size());
		Map<String, Object> row = captured.get(0);
		assertEquals(100L, row.get("company_id"));
		assertEquals("admin", row.get("channel"));
		assertEquals("global", row.get("inventory_source"));
		assertEquals("rule_read_fail", row.get("event"));
		assertEquals("db_error", row.get("reason"));
		assertFalse(row.containsKey("distributor_id"));
		assertFalse(row.containsKey("item_id"));
	}

	@Test
	@DisplayName("扣减失败日志含店铺/渠道/来源/事件及门店商品")
	void deductFail_fields() {
		List<Map<String, Object>> captured = new ArrayList<>();
		InventoryRuleObservability obs = new InventoryRuleObservability(captured::add);

		obs.deductFail(200L, "vshop", "store", "redis_timeout", 11L, 22L);

		Map<String, Object> row = captured.get(0);
		assertEquals(200L, row.get("company_id"));
		assertEquals("vshop", row.get("channel"));
		assertEquals("store", row.get("inventory_source"));
		assertEquals("deduct_fail", row.get("event"));
		assertEquals("redis_timeout", row.get("reason"));
		assertEquals(11L, row.get("distributor_id"));
		assertEquals(22L, row.get("item_id"));
	}

	@Test
	@DisplayName("覆盖计数日志含规则条数与关联对数")
	void coverageCounts_fields() {
		List<Map<String, Object>> captured = new ArrayList<>();
		InventoryRuleObservability obs = new InventoryRuleObservability(captured::add);

		obs.coverage(141L, 3, 12);

		Map<String, Object> row = captured.get(0);
		assertEquals(141L, row.get("company_id"));
		assertEquals("coverage", row.get("event"));
		assertEquals(3, row.get("override_rule_count"));
		assertEquals(12, row.get("override_pair_count"));
		assertTrue(row.containsKey("channel"));
	}

	@Test
	@DisplayName("无 sink 时默认不抛异常")
	void defaultCtor_safe() {
		InventoryRuleObservability obs = new InventoryRuleObservability();
		obs.ruleReadFail(1L, "admin", "global", "x");
		obs.deductFail(1L, "pos", "warehouse", "y", 2L, 3L);
		obs.coverage(1L, 0, 0);
	}
}
