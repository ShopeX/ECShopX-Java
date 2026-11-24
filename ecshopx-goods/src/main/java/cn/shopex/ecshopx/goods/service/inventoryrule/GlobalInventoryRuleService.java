package cn.shopex.ecshopx.goods.service.inventoryrule;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.inventoryrule.InventoryRuleGlobal;
import cn.shopex.ecshopx.goods.mapper.inventoryrule.InventoryRuleGlobalMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 店铺全局库存规则读写（ECX-11183，F-232）。
 *
 * <p>读取：行不存在返回 PRD 约定默认值并标记「未自定义」（AC-001）；行存在返回库内值 +
 * 「自定义」；读取异常直接向上抛出，不用默认值掩盖（AC-005）。
 *
 * <p>保存：先归一校验（AC-002/003/004），再按「店铺 + config_version」幂等写入——
 * 首次保存插入 version=1；已有规则走乐观锁更新（version +1）；并发冲突时保留服务端
 * 最新规则并提示刷新后重试。company_id 唯一键保证重复保存不产生多条生效规则。
 */
@Service
public class GlobalInventoryRuleService {

	private final InventoryRuleGlobalMapper inventoryRuleGlobalMapper;

	private final MessageSource messageSource;

	private final InventoryRuleObservability observability;

	/** 单测便捷构造：自行 new Observability。 */
	public GlobalInventoryRuleService(
			InventoryRuleGlobalMapper inventoryRuleGlobalMapper, MessageSource messageSource) {
		this(inventoryRuleGlobalMapper, messageSource, new InventoryRuleObservability());
	}

	@Autowired
	public GlobalInventoryRuleService(
			InventoryRuleGlobalMapper inventoryRuleGlobalMapper,
			MessageSource messageSource,
			InventoryRuleObservability observability) {
		this.inventoryRuleGlobalMapper = inventoryRuleGlobalMapper;
		this.messageSource = messageSource;
		this.observability = observability != null ? observability : new InventoryRuleObservability();
	}

	/** 读取当前店铺全局库存规则；无规则时返回 PRD 默认值（未自定义）。 */
	public Map<String, Object> getGlobalRule(long companyId) {
		try {
			InventoryRuleGlobal row = selectByCompanyId(companyId);
			if (row == null) {
				return defaults();
			}
			Map<String, Object> out = new LinkedHashMap<>();
			out.put("online_store_enabled", Boolean.TRUE.equals(row.getOnlineStoreEnabled()));
			out.put("online_warehouse_enabled", Boolean.TRUE.equals(row.getOnlineWarehouseEnabled()));
			out.put("online_priority", row.getOnlinePriority());
			out.put("offline_store_enabled", Boolean.TRUE.equals(row.getOfflineStoreEnabled()));
			out.put("offline_warehouse_enabled", Boolean.TRUE.equals(row.getOfflineWarehouseEnabled()));
			out.put("is_custom", true);
			out.put("config_version", row.getConfigVersion() == null ? 1L : row.getConfigVersion());
			out.put("updated", row.getUpdated());
			return out;
		} catch (ResourceException | BadRequestException ex) {
			throw ex;
		} catch (RuntimeException ex) {
			observability.ruleReadFail(companyId, "admin", "global", ex.getClass().getSimpleName());
			throw new ResourceException(
					InventoryRuleErrorMessages.message(
							messageSource, InventoryRuleErrorCodes.SERVICE_UNAVAILABLE));
		}
	}

	/** 保存当前店铺全局库存规则（插入或乐观锁更新，按店铺 + 版本幂等）。 */
	@Transactional
	public Map<String, Object> saveGlobalRule(long companyId, Map<String, Object> input) {
		Locale locale = LocaleContextHolder.getLocale();
		InventoryRuleSaveRules.NormalizedRule rule =
				InventoryRuleSaveRules.normalize(input, messageSource, locale);
		int now = (int) Instant.now().getEpochSecond();

		InventoryRuleGlobal existing = selectByCompanyId(companyId);
		if (existing == null) {
			return insertNew(companyId, rule, now, locale);
		}
		return updateExisting(companyId, existing, rule, now, input, locale);
	}

	private Map<String, Object> insertNew(
			long companyId, InventoryRuleSaveRules.NormalizedRule rule, int now, Locale locale) {
		InventoryRuleGlobal row = new InventoryRuleGlobal();
		row.setCompanyId(companyId);
		row.setOnlineStoreEnabled(rule.onlineStoreEnabled());
		row.setOnlineWarehouseEnabled(rule.onlineWarehouseEnabled());
		row.setOnlinePriority(rule.onlinePriority());
		row.setOfflineStoreEnabled(rule.offlineStoreEnabled());
		row.setOfflineWarehouseEnabled(rule.offlineWarehouseEnabled());
		row.setConfigVersion(1L);
		row.setCreated(now);
		row.setUpdated(now);
		try {
			inventoryRuleGlobalMapper.insert(row);
		} catch (DuplicateKeyException e) {
			// 并发首保存：唯一键兜底「不产生多条生效规则」，按版本冲突口径提示刷新
			throw conflict(locale);
		}
		return savedResult(1L, now);
	}

	private Map<String, Object> updateExisting(
			long companyId,
			InventoryRuleGlobal existing,
			InventoryRuleSaveRules.NormalizedRule rule,
			int now,
			Map<String, Object> input,
			Locale locale) {
		long clientVersion =
				InventoryRuleSaveRules.parseRequiredConfigVersion(input.get("config_version"), messageSource, locale);
		long dbVersion = existing.getConfigVersion() == null ? 1L : existing.getConfigVersion();
		if (clientVersion != dbVersion) {
			// 服务端保留最新规则（本分支不做任何写入），客户端刷新后重试
			throw conflict(locale);
		}
		LambdaUpdateWrapper<InventoryRuleGlobal> wrapper = new LambdaUpdateWrapper<>();
		wrapper
				.eq(InventoryRuleGlobal::getCompanyId, companyId)
				.eq(InventoryRuleGlobal::getConfigVersion, dbVersion)
				.set(InventoryRuleGlobal::getOnlineStoreEnabled, rule.onlineStoreEnabled())
				.set(InventoryRuleGlobal::getOnlineWarehouseEnabled, rule.onlineWarehouseEnabled())
				.set(InventoryRuleGlobal::getOnlinePriority, rule.onlinePriority())
				.set(InventoryRuleGlobal::getOfflineStoreEnabled, rule.offlineStoreEnabled())
				.set(InventoryRuleGlobal::getOfflineWarehouseEnabled, rule.offlineWarehouseEnabled())
				.set(InventoryRuleGlobal::getUpdated, now)
				.set(InventoryRuleGlobal::getConfigVersion, dbVersion + 1L);
		int rows = inventoryRuleGlobalMapper.update(null, wrapper);
		if (rows == 0) {
			throw conflict(locale);
		}
		return savedResult(dbVersion + 1L, now);
	}

	private InventoryRuleGlobal selectByCompanyId(long companyId) {
		return inventoryRuleGlobalMapper.selectOne(
				new LambdaQueryWrapper<InventoryRuleGlobal>()
						.eq(InventoryRuleGlobal::getCompanyId, companyId));
	}

	/**
	 * 公司创建钩子（ECX-11192/F-237）：幂等 INSERT 全局默认规则行，保证每公司必有规则行。
	 * 默认值与 {@link #getGlobalRule(long)} 懒加载口径一致（PRD F-232 AC-001）。
	 */
	@Transactional
	public void ensureDefaultGlobalRule(long companyId) {
		InventoryRuleGlobal existing = selectByCompanyId(companyId);
		if (existing != null) {
			return;
		}
		int now = (int) Instant.now().getEpochSecond();
		InventoryRuleGlobal row = new InventoryRuleGlobal();
		row.setCompanyId(companyId);
		row.setOnlineStoreEnabled(true);
		row.setOnlineWarehouseEnabled(false);
		row.setOnlinePriority(InventoryRuleGlobal.PRIORITY_STORE_FIRST);
		row.setOfflineStoreEnabled(true);
		row.setOfflineWarehouseEnabled(false);
		row.setConfigVersion(1L);
		row.setCreated(now);
		row.setUpdated(now);
		try {
			inventoryRuleGlobalMapper.insert(row);
		} catch (DuplicateKeyException e) {
			// 并发创建事件：已有行即达成目的
		}
	}

	/** F-232 AC-001：首次打开时的约定默认值（未自定义）。 */
	private static Map<String, Object> defaults() {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("online_store_enabled", true);
		out.put("online_warehouse_enabled", false);
		// PRD 默认口径「线上门店优先」；入库后单来源保存为 NULL，双来源保存实际选择
		out.put("online_priority", InventoryRuleGlobal.PRIORITY_STORE_FIRST);
		out.put("offline_store_enabled", true);
		out.put("offline_warehouse_enabled", false);
		out.put("is_custom", false);
		out.put("config_version", 1L);
		out.put("updated", null);
		return out;
	}

	private static Map<String, Object> savedResult(long configVersion, int updated) {
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("result", Boolean.TRUE);
		out.put("is_custom", true);
		out.put("config_version", configVersion);
		out.put("updated", updated);
		return out;
	}

	private BadRequestException conflict(Locale locale) {
		return new BadRequestException(
				InventoryRuleErrorMessages.message(
						messageSource, InventoryRuleErrorCodes.CONFIG_VERSION_CONFLICT, locale));
	}
}
