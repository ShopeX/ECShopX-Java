package cn.shopex.ecshopx.goods.service.presale;

import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_AMOUNT;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_END;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_MODE;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_MODE_AMOUNT;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_MODE_RATIO;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_RATIO;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_REFUNDABLE;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_START;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.ENABLED;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.END_ACTION;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.FULL_END;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.FULL_START;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.GRADE_IDS;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.LIMIT_ENABLED;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.LIMIT_NUM;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.CONFIRM_REMOVE_FROM_LIMIT_ACTIVITIES;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.PRESALE_TYPE;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.PRESALE_TYPE_DEPOSIT;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.PRESALE_TYPE_FULL;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.SHIP_DATE;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.SHIP_DAYS;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.SHIP_RULE;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.SHIP_RULE_SPECIFIED_DATE;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.SHIP_RULE_TAIL_DAYS;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.SPECIAL_USER_ONLY;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.TAIL_END;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.TAIL_START;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.goods.PresaleStartNoticeSchedulePort;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品级预售配置保存服务（ECX-10814 / F-201，ECX-10816 / F-202 扩展）。
 *
 * <p>职责：预售开关与基础配置的结构化保存与基础校验（方式/枚举/结构合法）。
 * ECX-10816 扩展：全款/定金支付时间窗口、定金金额上限（< 全 SKU 最低销售价）、
 * 定金可退默认值与方式切换清理语义（S3）。
 * ECX-10817 扩展：发货规则（指定日期 ≤ now+90 天 / 尾款后天数 1～90、全款禁选 tail_days）。
 * 发货规则、限购/会员细则校验由 ECX-10817/10820 扩展。
 * 保存只写 goods_presale_config，不创建任何独立预售活动记录（F-201 AC-004）。
 * 权限校验由管理端路由守卫（商品编辑权限）承担，服务层入口重复校验交由调用方传入的检查器。
 */
@Service
public class GoodsPresaleConfigSaveService {

	private static final Set<String> PRESALE_TYPES = Set.of(PRESALE_TYPE_FULL, PRESALE_TYPE_DEPOSIT);
	private static final Set<String> DEPOSIT_MODES = Set.of(DEPOSIT_MODE_RATIO, DEPOSIT_MODE_AMOUNT);
	private static final Set<Integer> DEPOSIT_RATIOS = Set.of(10, 20, 30, 40, 50);
	private static final Set<String> END_ACTIONS = Set.of("normal_sale", "offline");

	private static final Set<String> SHIP_RULES = Set.of(SHIP_RULE_SPECIFIED_DATE, SHIP_RULE_TAIL_DAYS);

	/** 发货日期最远窗口：now + 90 天（F-203 AC-004）。 */
	private static final int SHIP_WINDOW_SECONDS = 90 * 24 * 3600;

	private final GoodsPresaleConfigRepository repository;

	private final GoodsPresaleSkuPricePort skuPricePort;

	private final GoodsPresaleRecommendMutexService recommendMutex;

	private final GoodsPresaleGiftMutexService giftMutex;

	private final GoodsPresaleLimitMutexService limitMutex;

	private final ObjectProvider<PresaleStartNoticeSchedulePort> presaleStartNoticeSchedulePort;

	public GoodsPresaleConfigSaveService(
			GoodsPresaleConfigRepository repository,
			GoodsPresaleSkuPricePort skuPricePort,
			GoodsPresaleRecommendMutexService recommendMutex,
			GoodsPresaleGiftMutexService giftMutex,
			GoodsPresaleLimitMutexService limitMutex,
			ObjectProvider<PresaleStartNoticeSchedulePort> presaleStartNoticeSchedulePort) {
		this.repository = repository;
		this.skuPricePort = skuPricePort;
		this.recommendMutex = recommendMutex;
		this.giftMutex = giftMutex;
		this.limitMutex = limitMutex;
		this.presaleStartNoticeSchedulePort = presaleStartNoticeSchedulePort;
	}

	/**
	 * 保存商品预售配置（upsert）。
	 *
	 * <p>enabled=false 时不校验预售专属字段，且未出现的字段保留库中已有值（F-205 AC-004 兼容）。
	 */
	public GoodsPresaleConfig save(long companyId, long goodsId, Map<String, Object> payload) {
		return save(companyId, goodsId, payload, null);
	}
	/**
	 * 带操作人的保存入口：开启预售时在同一事务内清理推荐关系并记审计（F-209 AC-002）。
	 *
	 * @param operatorId 管理端操作人，系统调用可空
	 */
	@Transactional(rollbackFor = Exception.class)
	public GoodsPresaleConfig save(long companyId, long goodsId, Map<String, Object> payload, Long operatorId) {
		GoodsPresaleConfig existing = repository.findByCompanyAndGoods(companyId, goodsId);
		boolean enabled = truthy(payload.get(ENABLED), existing != null && Boolean.TRUE.equals(existing.getEnabled()));

		if (enabled) {
			// F-211（ECX-10977）：限购活动互斥二次确认流（契约 S7）
			List<Map<String, Object>> limitRefs =
					limitMutex.detectActiveLimitRefs(companyId, goodsId, (int) Instant.now().getEpochSecond());
			boolean confirmed = truthy(payload.get(CONFIRM_REMOVE_FROM_LIMIT_ACTIVITIES), false);
			if (!limitRefs.isEmpty() && !confirmed) {
				throw new ResourceException("PRESALE_LIMIT_CONFLICT:该商品已添加到限购活动中，是否确认从活动中剔除？");
			}
			if (!limitRefs.isEmpty()) {
				limitMutex.removeFromLimitActivities(companyId, goodsId, operatorId);
			}
			// F-209 AC-002/AC-003：开启预售同事务清理推荐关系，失败整体回滚
			recommendMutex.removeAllRecommendRelations(companyId, goodsId, operatorId);
			// F-210 AC-001/AC-003：赠品互斥原子校验（SKU 标记 + 未结束满赠活动引用），拒绝则不落库
			giftMutex.assertCanEnablePresale(companyId, goodsId);
		}

		GoodsPresaleConfig config = existing == null ? new GoodsPresaleConfig() : existing;
		config.setCompanyId(companyId);
		config.setGoodsId(goodsId);
		config.setEnabled(enabled);

		if (enabled) {
			applyEnabledFields(config, payload);
			int now = (int) Instant.now().getEpochSecond();
			Integer end = PRESALE_TYPE_DEPOSIT.equals(config.getPresaleType())
					? config.getTailEnd()
					: config.getFullEnd();
			config.setEndStatus(end != null && end >= now ? "running" : "ended");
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
		schedulePresaleStartNotice(config);
		return config;
	}

	/** ECX-11314：开启且 running 时按开售时间前 10 分钟调度订阅消息。 */
	private void schedulePresaleStartNotice(GoodsPresaleConfig config) {
		if (config == null
				|| !Boolean.TRUE.equals(config.getEnabled())
				|| !"running".equals(config.getEndStatus())) {
			return;
		}
		Integer saleStart =
				PRESALE_TYPE_DEPOSIT.equals(config.getPresaleType())
						? config.getDepositStart()
						: config.getFullStart();
		if (saleStart == null || saleStart <= 0) {
			return;
		}
		PresaleStartNoticeSchedulePort port = presaleStartNoticeSchedulePort.getIfAvailable();
		if (port == null) {
			return;
		}
		port.scheduleAtSaleStart(config.getCompanyId(), config.getGoodsId(), saleStart);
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
			// 方式切换清理（契约 S3）：定金预售清空全款时间
			config.setFullStart(null);
			config.setFullEnd(null);
			applyDepositFields(config, payload);
		} else {
			// 全款预售不展示定金、尾款和定金退款配置（F-202），切换时服务端清空
			config.setDepositMode(null);
			config.setDepositRatio(null);
			config.setDepositAmount(null);
			config.setDepositRefundable(Boolean.FALSE);
			config.setDepositStart(null);
			config.setDepositEnd(null);
			config.setTailStart(null);
			config.setTailEnd(null);
			applyFullTimes(config, payload);
		}
		applyShipRule(config, payload, presaleType);
		applyLimitAndMember(config, payload);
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
			Integer minPrice = skuPricePort.minSalePrice(config.getCompanyId(), config.getGoodsId());
			if (minPrice != null && amount >= minPrice) {
				throw new ResourceException("定金金额必须小于 SKU 最低销售价");
			}
			config.setDepositAmount(amount);
			config.setDepositRatio(null);
		}
		// F-202 AC-005：未配置定金可退时默认不可退
		Boolean refundable = boolOrNull(payload.get(DEPOSIT_REFUNDABLE));
		config.setDepositRefundable(refundable != null ? refundable : Boolean.FALSE);
		applyDepositAndTailTimes(config, payload);
	}

	/** F-202 AC-006：全款支付开始/截止必填，开始必须早于截止（相同拒绝，PRD 边界）。 */
	private void applyFullTimes(GoodsPresaleConfig config, Map<String, Object> payload) {
		Integer start = intOrNull(payload.get(FULL_START));
		Integer end = intOrNull(payload.get(FULL_END));
		if (start == null || end == null) {
			throw new ResourceException("请填写全款支付开始和截止时间");
		}
		if (start >= end) {
			throw new ResourceException("开始时间必须早于截止时间");
		}
		config.setFullStart(start);
		config.setFullEnd(end);
	}

	/** F-202 AC-004+边界：定金/尾款时间必填、定金窗口开始早于截止、尾款窗口不早于定金截止。 */
	private void applyDepositAndTailTimes(GoodsPresaleConfig config, Map<String, Object> payload) {
		Integer depositStart = intOrNull(payload.get(DEPOSIT_START));
		Integer depositEnd = intOrNull(payload.get(DEPOSIT_END));
		if (depositStart == null || depositEnd == null) {
			throw new ResourceException("请填写定金支付开始和截止时间");
		}
		if (depositStart >= depositEnd) {
			throw new ResourceException("开始时间必须早于截止时间");
		}
		Integer tailStart = intOrNull(payload.get(TAIL_START));
		Integer tailEnd = intOrNull(payload.get(TAIL_END));
		if (tailStart == null || tailEnd == null) {
			throw new ResourceException("请填写尾款支付开始和截止时间");
		}
		if (tailStart > tailEnd) {
			throw new ResourceException("开始时间必须早于截止时间");
		}
		if (tailStart < depositEnd) {
			throw new ResourceException("尾款开始时间不得早于定金截止时间");
		}
		config.setDepositStart(depositStart);
		config.setDepositEnd(depositEnd);
		config.setTailStart(tailStart);
		config.setTailEnd(tailEnd);
	}

	/**
	 * F-203：发货规则校验。
	 *
	 * <p>未提交 ship_rule 时保留库中已有值；指定日期模式必填且 ≤ now+90 天；
	 * 尾款后天数模式须 1～90；全款预售禁选 tail_days（AC-003）。
	 */
	private void applyShipRule(GoodsPresaleConfig config, Map<String, Object> payload, String presaleType) {
		Object ruleValue = payload.get(SHIP_RULE);
		if (ruleValue == null) {
			return;
		}
		String rule = stringVal(ruleValue);
		if (!SHIP_RULES.contains(rule)) {
			throw new ResourceException("发货规则不合法");
		}
		if (PRESALE_TYPE_FULL.equals(presaleType) && SHIP_RULE_TAIL_DAYS.equals(rule)) {
			throw new ResourceException("全款预售不支持尾款后发货");
		}
		if (SHIP_RULE_SPECIFIED_DATE.equals(rule)) {
			Integer shipDate = intOrNull(payload.get(SHIP_DATE));
			if (shipDate == null) {
				throw new ResourceException("请选择预计发货时间");
			}
			if (shipDate > (int) (Instant.now().getEpochSecond() + SHIP_WINDOW_SECONDS)) {
				throw new ResourceException("发货日期超出 90 天范围");
			}
			config.setShipRule(rule);
			config.setShipDate(shipDate);
			config.setShipDays(null);
		} else {
			Integer shipDays = intOrNull(payload.get(SHIP_DAYS));
			if (shipDays == null || shipDays < 1 || shipDays > 90) {
				throw new ResourceException("尾款后发货天数须为 1～90 的整数");
			}
			config.setShipRule(rule);
			config.setShipDays(shipDays);
			config.setShipDate(null);
		}
	}

	/** F-204：限购与特定用户购买校验（AC-001/002），开启时对应字段必填。 */
	private void applyLimitAndMember(GoodsPresaleConfig config, Map<String, Object> payload) {
		Boolean limitEnabled = boolOrNull(payload.get(LIMIT_ENABLED));
		if (limitEnabled != null) {
			config.setLimitEnabled(limitEnabled);
		}
		if (Boolean.TRUE.equals(config.getLimitEnabled())) {
			Integer limitNum = intOrNull(payload.get(LIMIT_NUM));
			if (limitNum == null) {
				throw new ResourceException("请输入限购数量");
			}
			if (limitNum < 1 || limitNum > 9999) {
				throw new ResourceException("限购数量须为 1～9999 的整数");
			}
			config.setLimitNum(limitNum);
		}
		Boolean specialOnly = boolOrNull(payload.get(SPECIAL_USER_ONLY));
		if (specialOnly != null) {
			config.setSpecialUserOnly(specialOnly);
		}
		if (Boolean.TRUE.equals(config.getSpecialUserOnly())) {
			String gradeIds = gradeIdsToJson(payload.get(GRADE_IDS));
			if (gradeIds == null || "[]".equals(gradeIds)) {
				throw new ResourceException("请选择允许购买的会员等级");
			}
			config.setGradeIds(gradeIds);
		}
	}

	/** 会员等级 ID 集合转 JSON 字符串存储（数组/字符串均可）。 */
	private static String gradeIdsToJson(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Collection<?> c) {
			return c.stream().map(String::valueOf).collect(Collectors.joining(",", "[", "]"));
		}
		String s = String.valueOf(value).trim();
		return s.isEmpty() ? null : s;
	}

	private void applyIfPresent(Map<String, Object> payload, String key, java.util.function.Consumer<Object> consumer) {
		Object value = payload.get(key);
		if (value != null) {
			consumer.accept(value);
		}
	}

	/** 原型 v-model 别名归一（ECX-10977 联调兼容）：snake_case 为主，缺省时取原型名。
	 * 直接改传入 Map，使配置保存与库存提取共用同一套键。 */
	private static void normalizeAliases(Map<String, Object> presale) {
		copyIfAbsent(presale, "presaleType", "presale_type");
		copyIfAbsent(presale, "collectionMode", "deposit_mode");
		copyIfAbsent(presale, "depositPercent", "deposit_ratio");
		copyIfAbsent(presale, "depositAmount", "deposit_amount");
		copyIfAbsent(presale, "depositRefundable", "deposit_refundable");
		copyIfAbsent(presale, "depositStart", "deposit_start");
		copyIfAbsent(presale, "depositEnd", "deposit_end");
		copyIfAbsent(presale, "tailStart", "tail_start");
		copyIfAbsent(presale, "tailEnd", "tail_end");
		copyIfAbsent(presale, "fullStart", "full_start");
		copyIfAbsent(presale, "fullEnd", "full_end");
		copyIfAbsent(presale, "shippingMode", "ship_rule");
		copyIfAbsent(presale, "shippingDate", "ship_date");
		copyIfAbsent(presale, "tailPaymentDays", "ship_days");
		copyIfAbsent(presale, "limitEnabled", "limit_enabled");
		copyIfAbsent(presale, "limit", "limit_num");
		copyIfAbsent(presale, "specialUserOnly", "special_user_only");
		copyIfAbsent(presale, "memberLevels", "grade_ids");
		copyIfAbsent(presale, "afterPresaleAction", "end_action");
	}

	private static void copyIfAbsent(Map<String, Object> m, String from, String to) {
		if (!m.containsKey(to) && m.containsKey(from)) {
			m.put(to, m.get(from));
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

	private static Boolean boolOrNull(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Boolean b) {
			return b;
		}
		String s = String.valueOf(value);
		if ("true".equalsIgnoreCase(s) || "1".equals(s)) {
			return Boolean.TRUE;
		}
		if ("false".equalsIgnoreCase(s) || "0".equals(s)) {
			return Boolean.FALSE;
		}
		return null;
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
