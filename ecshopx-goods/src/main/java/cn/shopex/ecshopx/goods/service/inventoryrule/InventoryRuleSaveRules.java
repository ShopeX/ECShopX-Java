package cn.shopex.ecshopx.goods.service.inventoryrule;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleGlobal;
import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;

/**
 * 库存规则保存参数解析与校验（F-232 口径，模式对齐 {@code MemberSigninActivitySaveRules}）：
 *
 * <ul>
 *   <li>线上至少一种来源（AC-002）；双来源必须带合法优先级（AC-003），单来源优先级清空；
 *   <li>线下门店库存恒开（AC-004），线下仓库库存默认关；线下优先级固定门店→仓库；
 *   <li>布尔/优先级入参宽松解析（true/1/"1"/"true"），来源字段缺失按 false 处理，
 *       「都不勾选」交由 {@code ONLINE_SOURCE_REQUIRED} 拒绝，不静默回默认。
 * </ul>
 */
public final class InventoryRuleSaveRules {

	private InventoryRuleSaveRules() {}

	public static boolean truthy(Object raw, boolean defaultValue) {
		if (raw == null) {
			return defaultValue;
		}
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw instanceof Number n) {
			return n.intValue() != 0;
		}
		String s = raw.toString().trim();
		if (s.isEmpty()) {
			return defaultValue;
		}
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	/** 归一线上优先级：null/空白 → null；仅接受 store_first / warehouse_first。 */
	public static String normalizeOnlinePriority(Object raw) {
		if (raw == null) {
			return null;
		}
		String s = raw.toString().trim();
		if (s.isEmpty()) {
			return null;
		}
		if (InventoryRuleGlobal.PRIORITY_STORE_FIRST.equals(s)
				|| InventoryRuleGlobal.PRIORITY_WAREHOUSE_FIRST.equals(s)) {
			return s;
		}
		return null;
	}

	/**
	 * 解析更新路径必传的 config_version；缺失、非数字或 &lt;1 报 {@code CONFIG_VERSION_REQUIRED}。
	 *
	 * <p>F-232 并发口径：更新必须携带读取时返回的版本号，版本不一致由服务层乐观锁拒绝。
	 */
	public static long parseRequiredConfigVersion(Object raw, MessageSource messageSource, Locale locale) {
		Long value = parsePositiveLong(raw);
		if (value == null) {
			throw badRequest(messageSource, locale, InventoryRuleErrorCodes.CONFIG_VERSION_REQUIRED);
		}
		return value;
	}

	private static Long parsePositiveLong(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			long v = n.longValue();
			return v > 0 ? v : null;
		}
		String s = raw.toString().trim();
		if (s.isEmpty()) {
			return null;
		}
		try {
			long v = Long.parseLong(s);
			return v > 0 ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * 保存入参归一 + 校验；非法组合直接抛 422（错误码见 {@link InventoryRuleErrorCodes}）。
	 *
	 * <p>返回的 {@link NormalizedRule} 已落实：单来源清空线上优先级、线下门店恒开（AC-004）、
	 * 线下优先级固定门店→仓库，可直接入库。
	 */
	public static NormalizedRule normalize(Map<String, Object> input, MessageSource messageSource, Locale locale) {
		boolean onlineStore = truthy(input.get("online_store_enabled"), false);
		boolean onlineWarehouse = truthy(input.get("online_warehouse_enabled"), false);
		if (!onlineStore && !onlineWarehouse) {
			// F-232 AC-002
			throw badRequest(messageSource, locale, InventoryRuleErrorCodes.ONLINE_SOURCE_REQUIRED);
		}
		String onlinePriority;
		if (onlineStore && onlineWarehouse) {
			// F-232 AC-003：双来源必须配置优先级
			String raw = normalizeOnlinePriority(input.get("online_priority"));
			if (raw == null) {
				Object supplied = input.get("online_priority");
				boolean suppliedButInvalid =
						supplied != null && !supplied.toString().trim().isEmpty();
				throw badRequest(
						messageSource,
						locale,
						suppliedButInvalid
								? InventoryRuleErrorCodes.ONLINE_PRIORITY_INVALID
								: InventoryRuleErrorCodes.ONLINE_PRIORITY_REQUIRED);
			}
			onlinePriority = raw;
		} else {
			onlinePriority = null;
		}
		return new NormalizedRule(
				onlineStore,
				onlineWarehouse,
				onlinePriority,
				/* 线下门店库存恒 true（F-232 AC-004） */ true,
				truthy(input.get("offline_warehouse_enabled"), false),
				InventoryRuleGlobal.PRIORITY_STORE_FIRST);
	}

	private static BadRequestException badRequest(
			MessageSource messageSource, Locale locale, String errorCode) {
		return new BadRequestException(InventoryRuleErrorMessages.message(messageSource, errorCode, locale));
	}

	/** 归一后的可入库字段。 */
	public record NormalizedRule(
			boolean onlineStoreEnabled,
			boolean onlineWarehouseEnabled,
			String onlinePriority,
			boolean offlineStoreEnabled,
			boolean offlineWarehouseEnabled,
			String offlinePriority) {}
}
