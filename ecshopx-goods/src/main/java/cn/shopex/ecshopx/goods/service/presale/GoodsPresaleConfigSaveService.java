package cn.shopex.ecshopx.goods.service.presale;

import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_AMOUNT;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_MODE;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_MODE_AMOUNT;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_MODE_RATIO;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_RATIO;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.ENABLED;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.END_ACTION;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.PRESALE_TYPE;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.PRESALE_TYPE_DEPOSIT;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.PRESALE_TYPE_FULL;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * 商品级预售配置保存服务（ECX-10814 / F-201）。
 *
 * <p>职责：预售开关与基础配置的结构化保存与基础校验（方式/枚举/结构合法）。
 * 时间关系、定金比例细则、发货规则、限购/会员细则校验由 ECX-10816/10817/10820 扩展。
 * 保存只写 goods_presale_config，不创建任何独立预售活动记录（F-201 AC-004）。
 * 权限校验由管理端路由守卫（商品编辑权限）承担，服务层入口重复校验交由调用方传入的检查器。
 */
@Service
public class GoodsPresaleConfigSaveService {

	private static final Set<String> PRESALE_TYPES = Set.of(PRESALE_TYPE_FULL, PRESALE_TYPE_DEPOSIT);
	private static final Set<String> DEPOSIT_MODES = Set.of(DEPOSIT_MODE_RATIO, DEPOSIT_MODE_AMOUNT);
	private static final Set<Integer> DEPOSIT_RATIOS = Set.of(10, 20, 30, 40, 50);
	private static final Set<String> END_ACTIONS = Set.of("normal_sale", "offline");

	private final GoodsPresaleConfigRepository repository;

	public GoodsPresaleConfigSaveService(GoodsPresaleConfigRepository repository) {
		this.repository = repository;
	}

	/**
	 * 保存商品预售配置（upsert）。
	 *
	 * <p>enabled=false 时不校验预售专属字段，且未出现的字段保留库中已有值（F-205 AC-004 兼容）。
	 */
	public GoodsPresaleConfig save(long companyId, long goodsId, Map<String, Object> payload) {
		GoodsPresaleConfig existing = repository.findByCompanyAndGoods(companyId, goodsId);
		boolean enabled = truthy(payload.get(ENABLED), existing != null && Boolean.TRUE.equals(existing.getEnabled()));

		GoodsPresaleConfig config = existing == null ? new GoodsPresaleConfig() : existing;
		config.setCompanyId(companyId);
		config.setGoodsId(goodsId);
		config.setEnabled(enabled);

		if (enabled) {
			applyEnabledFields(config, payload);
		} else {
			// 开关关闭：仅允许同步基础字段，不校验、不清空预售专属数据
			applyIfPresent(payload, END_ACTION, value -> {
				String endAction = stringVal(value);
				if (!END_ACTIONS.contains(endAction)) {
					throw new ResourceException("预售结束处理方式不合法");
				}
				config.setEndAction(endAction);
			});
		}

		int now = (int) Instant.now().getEpochSecond();
		if (config.getCreated() == null) {
			config.setCreated(now);
		}
		config.setUpdated(now);
		repository.save(config);
		return config;
	}

	private void applyEnabledFields(GoodsPresaleConfig config, Map<String, Object> payload) {
		String presaleType = stringVal(payload.get(PRESALE_TYPE));
		if (!PRESALE_TYPES.contains(presaleType)) {
			throw new ResourceException("预售方式不合法");
		}
		config.setPresaleType(presaleType);
		applyIfPresent(payload, END_ACTION, value -> {
			String endAction = stringVal(value);
			if (!END_ACTIONS.contains(endAction)) {
				throw new ResourceException("预售结束处理方式不合法");
			}
			config.setEndAction(endAction);
		});

		if (PRESALE_TYPE_DEPOSIT.equals(presaleType)) {
			applyDepositFields(config, payload);
		} else {
			// 全款预售不保存定金配置（F-202）
			config.setDepositMode(null);
			config.setDepositRatio(null);
			config.setDepositAmount(null);
			config.setDepositRefundable(Boolean.FALSE);
		}
	}

	private void applyDepositFields(GoodsPresaleConfig config, Map<String, Object> payload) {
		String mode = stringVal(payload.get(DEPOSIT_MODE));
		if (!DEPOSIT_MODES.contains(mode)) {
			throw new ResourceException("定金收取方式不合法");
		}
		config.setDepositMode(mode);
		if (DEPOSIT_MODE_RATIO.equals(mode)) {
			Integer ratio = intOrNull(payload.get(DEPOSIT_RATIO));
			if (ratio == null || !DEPOSIT_RATIOS.contains(ratio)) {
				throw new ResourceException("定金比例仅支持 10%、20%、30%、40%、50%");
			}
			config.setDepositRatio(ratio);
			config.setDepositAmount(null);
		} else {
			Integer amount = intOrNull(payload.get(DEPOSIT_AMOUNT));
			if (amount == null || amount <= 0) {
				throw new ResourceException("定金金额必须大于 0");
			}
			config.setDepositAmount(amount);
			config.setDepositRatio(null);
		}
	}

	private void applyIfPresent(Map<String, Object> payload, String key, java.util.function.Consumer<Object> consumer) {
		Object value = payload.get(key);
		if (value != null) {
			consumer.accept(value);
		}
	}

	private static boolean truthy(Object value, boolean fallback) {
		if (value == null) {
			return fallback;
		}
		if (value instanceof Boolean b) {
			return b;
		}
		String s = String.valueOf(value);
		return "true".equalsIgnoreCase(s) || "1".equals(s);
	}

	private static String stringVal(Object value) {
		return value == null ? "" : String.valueOf(value);
	}

	private static Integer intOrNull(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.valueOf(String.valueOf(value).trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
