package cn.shopex.ecshopx.goods.service.inventoryrule;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 库存规则可观测性（ECX-11195 / F-238 AC-004）：结构化日志，按店铺/渠道/来源追踪；
 * 扣减/读规则失败路径可附带门店、商品（item）便于排障。
 *
 * <p>本期不引入 Micrometer；覆盖率只输出 override 条数与关联对数，不算全店百分比。
 */
@Service
public class InventoryRuleObservability {

	private static final Logger log = LoggerFactory.getLogger(InventoryRuleObservability.class);

	private final Consumer<Map<String, Object>> sink;

	/** Spring 注入用：必须标 {@link Autowired}，否则双构造器会误选 Consumer 形参构造器。 */
	@Autowired
	public InventoryRuleObservability() {
		this(InventoryRuleObservability::defaultSink);
	}

	/** 测试可注入 sink 捕获字段；无 {@link Autowired}，Spring 不会选用此构造器。 */
	public InventoryRuleObservability(Consumer<Map<String, Object>> sink) {
		this.sink = sink != null ? sink : InventoryRuleObservability::defaultSink;
	}

	public void ruleReadFail(long companyId, String channel, String inventorySource, String reason) {
		ruleReadFail(companyId, channel, inventorySource, reason, null, null);
	}

	public void ruleReadFail(
			long companyId,
			String channel,
			String inventorySource,
			String reason,
			Long distributorId,
			Long itemId) {
		emit(companyId, channel, inventorySource, "rule_read_fail", reason, distributorId, itemId, null, null);
	}

	public void deductFail(long companyId, String channel, String inventorySource, String reason) {
		deductFail(companyId, channel, inventorySource, reason, null, null);
	}

	public void deductFail(
			long companyId,
			String channel,
			String inventorySource,
			String reason,
			Long distributorId,
			Long itemId) {
		emit(companyId, channel, inventorySource, "deduct_fail", reason, distributorId, itemId, null, null);
	}

	public void coverage(long companyId, int overrideRuleCount, int overridePairCount) {
		emit(companyId, "admin", null, "coverage", null, null, null, overrideRuleCount, overridePairCount);
	}

	private void emit(
			long companyId,
			String channel,
			String inventorySource,
			String event,
			String reason,
			Long distributorId,
			Long itemId,
			Integer overrideRuleCount,
			Integer overridePairCount) {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("company_id", companyId);
		row.put("channel", channel == null ? "" : channel);
		if (inventorySource != null) {
			row.put("inventory_source", inventorySource);
		}
		row.put("event", event);
		if (reason != null) {
			row.put("reason", reason);
		}
		if (distributorId != null && distributorId > 0L) {
			row.put("distributor_id", distributorId);
		}
		if (itemId != null && itemId > 0L) {
			row.put("item_id", itemId);
		}
		if (overrideRuleCount != null) {
			row.put("override_rule_count", overrideRuleCount);
		}
		if (overridePairCount != null) {
			row.put("override_pair_count", overridePairCount);
		}
		sink.accept(row);
	}

	private static void defaultSink(Map<String, Object> row) {
		log.info(
				"inventory_rule_metric company_id={} channel={} inventory_source={} event={} reason={} distributor_id={} item_id={} override_rule_count={} override_pair_count={}",
				row.get("company_id"),
				row.get("channel"),
				row.getOrDefault("inventory_source", ""),
				row.get("event"),
				row.getOrDefault("reason", ""),
				row.getOrDefault("distributor_id", ""),
				row.getOrDefault("item_id", ""),
				row.getOrDefault("override_rule_count", ""),
				row.getOrDefault("override_pair_count", ""));
	}
}
