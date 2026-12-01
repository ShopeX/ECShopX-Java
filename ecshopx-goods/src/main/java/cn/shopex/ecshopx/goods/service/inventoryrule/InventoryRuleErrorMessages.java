package cn.shopex.ecshopx.goods.service.inventoryrule;

import java.util.Locale;
import java.util.Map;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

/**
 * 库存规则错误文案：i18n key = {@code goods.inventory.rule.*}，缺失时回退中文
 * （模式与 {@code GoodsRecommendErrorMessages} 一致）。
 */
public final class InventoryRuleErrorMessages {

	private static final Map<String, String> I18N_KEYS =
			Map.ofEntries(
					Map.entry(
							InventoryRuleErrorCodes.ONLINE_SOURCE_REQUIRED,
							"goods.inventory.rule.online_source_required"),
					Map.entry(
							InventoryRuleErrorCodes.ONLINE_PRIORITY_REQUIRED,
							"goods.inventory.rule.online_priority_required"),
					Map.entry(
							InventoryRuleErrorCodes.ONLINE_PRIORITY_INVALID,
							"goods.inventory.rule.online_priority_invalid"),
					Map.entry(
							InventoryRuleErrorCodes.CONFIG_VERSION_CONFLICT,
							"goods.inventory.rule.config_version_conflict"),
					Map.entry(
							InventoryRuleErrorCodes.CONFIG_VERSION_REQUIRED,
							"goods.inventory.rule.config_version_required"),
					Map.entry(
							InventoryRuleErrorCodes.ITEM_CONFLICT,
							"goods.inventory.rule.item_conflict"),
					Map.entry(
							InventoryRuleErrorCodes.ALL_ITEMS_CONFLICT,
							"goods.inventory.rule.all_items_conflict"),
					Map.entry(
							InventoryRuleErrorCodes.GOODS_EMPTY,
							"goods.inventory.rule.goods_empty"),
					Map.entry(
							InventoryRuleErrorCodes.ITEM_EMPTY,
							"goods.inventory.rule.item_empty"),
					Map.entry(
							InventoryRuleErrorCodes.SAVE_DEBOUNCED,
							"goods.inventory.rule.save_debounced"),
					Map.entry(
							InventoryRuleErrorCodes.DISTRIBUTOR_EMPTY,
							"goods.inventory.rule.distributor_empty"),
					Map.entry(
							InventoryRuleErrorCodes.NAME_EMPTY,
							"goods.inventory.rule.name_empty"),
					Map.entry(
							InventoryRuleErrorCodes.ITEM_NOT_SYNCED,
							"goods.inventory.rule.item_not_synced"),
					Map.entry(
							InventoryRuleErrorCodes.ITEM_SUPPLIER_FORBIDDEN,
							"goods.inventory.rule.item_supplier_forbidden"),
					Map.entry(
							InventoryRuleErrorCodes.OVERRIDE_NOT_FOUND,
							"goods.inventory.rule.override_not_found"),
					Map.entry(
							InventoryRuleErrorCodes.ALL_ITEMS_GOODS_REMOVE,
							"goods.inventory.rule.all_items_goods_remove"),
					Map.entry(
							InventoryRuleErrorCodes.REL_REMOVE_IDS_EMPTY,
							"goods.inventory.rule.rel_remove_ids_empty"),
					Map.entry(
							InventoryRuleErrorCodes.REL_MIN_DISTRIBUTOR,
							"goods.inventory.rule.rel_min_distributor"),
					Map.entry(
							InventoryRuleErrorCodes.REL_MIN_GOODS,
							"goods.inventory.rule.rel_min_goods"),
					Map.entry(
							InventoryRuleErrorCodes.REL_NOT_IN_RULE,
							"goods.inventory.rule.rel_not_in_rule"),
					Map.entry(
							InventoryRuleErrorCodes.SERVICE_UNAVAILABLE,
							"goods.inventory.rule.service_unavailable"));

	private static final Map<String, String> ZH_CN_FALLBACKS =
			Map.ofEntries(
					Map.entry(
							InventoryRuleErrorCodes.ONLINE_SOURCE_REQUIRED, "线上渠道至少选择一种库存来源"),
					Map.entry(
							InventoryRuleErrorCodes.ONLINE_PRIORITY_REQUIRED,
							"线上同时开启门店与仓库库存时，必须选择扣减优先级"),
					Map.entry(
							InventoryRuleErrorCodes.ONLINE_PRIORITY_INVALID, "线上库存扣减优先级无效"),
					Map.entry(
							InventoryRuleErrorCodes.CONFIG_VERSION_CONFLICT, "库存规则已被他人修改，请刷新后重试"),
					Map.entry(
							InventoryRuleErrorCodes.CONFIG_VERSION_REQUIRED, "缺少库存规则版本，请刷新后重试"),
					Map.entry(InventoryRuleErrorCodes.ITEM_CONFLICT, "设置重复"),
					Map.entry(InventoryRuleErrorCodes.ALL_ITEMS_CONFLICT, "设置重复"),
					Map.entry(InventoryRuleErrorCodes.GOODS_EMPTY, "请至少选择一个商品"),
					Map.entry(InventoryRuleErrorCodes.ITEM_EMPTY, "请至少选择一个商品"),
					Map.entry(InventoryRuleErrorCodes.SAVE_DEBOUNCED, "操作过于频繁，请稍后再试"),
					Map.entry(InventoryRuleErrorCodes.DISTRIBUTOR_EMPTY, "请至少选择一个门店"),
					Map.entry(InventoryRuleErrorCodes.NAME_EMPTY, "请填写规则名称"),
					Map.entry(InventoryRuleErrorCodes.ITEM_NOT_SYNCED, "商品未同步到店铺，无法加入规则"),
					Map.entry(InventoryRuleErrorCodes.ITEM_SUPPLIER_FORBIDDEN, "供应商商品不支持设置库存规则"),
					Map.entry(InventoryRuleErrorCodes.OVERRIDE_NOT_FOUND, "规则不存在"),
					Map.entry(InventoryRuleErrorCodes.ALL_ITEMS_GOODS_REMOVE, "全部商品规则不支持移出商品"),
					Map.entry(InventoryRuleErrorCodes.REL_REMOVE_IDS_EMPTY, "请选择要移除的门店或商品"),
					Map.entry(InventoryRuleErrorCodes.REL_MIN_DISTRIBUTOR, "请至少保留一家门店"),
					Map.entry(InventoryRuleErrorCodes.REL_MIN_GOODS, "请至少保留一个商品"),
					Map.entry(InventoryRuleErrorCodes.REL_NOT_IN_RULE, "所选门店或商品不在该规则内"),
					Map.entry(
							InventoryRuleErrorCodes.SERVICE_UNAVAILABLE, "库存服务暂不可用，请稍后重试"));

	private InventoryRuleErrorMessages() {}

	public static String message(MessageSource messageSource, String errorCode) {
		return message(messageSource, errorCode, LocaleContextHolder.getLocale());
	}

	public static String message(MessageSource messageSource, String errorCode, Locale locale) {
		if (messageSource == null || errorCode == null) {
			return errorCode;
		}
		String key = I18N_KEYS.get(errorCode);
		if (key == null) {
			return errorCode;
		}
		Locale effective = locale != null ? locale : Locale.SIMPLIFIED_CHINESE;
		String fallback = ZH_CN_FALLBACKS.getOrDefault(errorCode, errorCode);
		return messageSource.getMessage(key, null, fallback, effective);
	}
}
