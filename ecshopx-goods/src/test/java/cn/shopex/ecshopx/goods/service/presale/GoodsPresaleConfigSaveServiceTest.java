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
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.goods.PresaleStartNoticeSchedulePort;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

/** ECX-10814 / F-201 商品预售配置保存校验。 */
@ExtendWith(MockitoExtension.class)
class GoodsPresaleConfigSaveServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long GOODS_ID = 2002L;

	@Mock GoodsPresaleConfigRepository repository;

	@Mock GoodsPresaleSkuPricePort skuPricePort;

	@Mock GoodsPresaleRecommendMutexService recommendMutex;

	@Mock GoodsPresaleGiftMutexService giftMutex;

	@Mock GoodsPresaleLimitMutexService limitMutex;

	@Mock ObjectProvider<PresaleStartNoticeSchedulePort> presaleStartNoticeSchedulePort;

	@Mock PresaleStartNoticeSchedulePort schedulePort;

	GoodsPresaleConfigSaveService service;

	@BeforeEach
	void setUp() {
		lenient().when(presaleStartNoticeSchedulePort.getIfAvailable()).thenReturn(null);
		service =
				new GoodsPresaleConfigSaveService(
						repository,
						skuPricePort,
						recommendMutex,
						giftMutex,
						limitMutex,
						presaleStartNoticeSchedulePort);
	}

	private Map<String, Object> payload(boolean enabled, String presaleType) {
		Map<String, Object> p = new HashMap<>();
		p.put(ENABLED, enabled);
		p.put(PRESALE_TYPE, presaleType);
		return p;
	}

	/** F-201 AC-002：开关关闭时不校验预售专属字段。 */
	@Test
	void saveWithDisabledSkipsPresaleFieldValidation() {
		Map<String, Object> p = payload(false, "invalid_type");
		p.put(DEPOSIT_RATIO, 999);

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getEnabled()).isFalse();
		assertThat(result.getPresaleType()).isEqualTo("full");
		verify(repository).save(any(GoodsPresaleConfig.class));
	}

	/** F-205 AC-004：开关关闭时不清空已保存的预售数据。 */
	@Test
	void saveWithDisabledKeepsExistingPresaleData() {
		GoodsPresaleConfig existing = new GoodsPresaleConfig();
		existing.setId(7L);
		existing.setCompanyId(COMPANY_ID);
		existing.setGoodsId(GOODS_ID);
		existing.setEnabled(true);
		existing.setPresaleType(PRESALE_TYPE_DEPOSIT);
		existing.setDepositMode(DEPOSIT_MODE_RATIO);
		existing.setDepositRatio(30);
		when(repository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(existing);

		Map<String, Object> p = new HashMap<>();
		p.put(ENABLED, false);

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getEnabled()).isFalse();
		assertThat(result.getPresaleType()).isEqualTo(PRESALE_TYPE_DEPOSIT);
		assertThat(result.getDepositRatio()).isEqualTo(30);
	}

	/** enabled=true 且方式非法时拒绝保存。 */
	@Test
	void saveWithInvalidPresaleTypeRejected() {
		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, payload(true, "group")))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("预售方式不合法");
		verify(repository, never()).save(any());
	}

	/** F-202 基础枚举（结构校验）：按比例收取仅允许固定枚举。 */
	@Test
	void saveDepositWithInvalidRatioRejected() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_RATIO);
		p.put(DEPOSIT_RATIO, 25);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("10%");
	}

	/** 按金额收取时金额必须大于 0。 */
	@Test
	void saveDepositWithNonPositiveAmountRejected() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_AMOUNT);
		p.put("deposit_amount", 0);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("大于 0");
	}

	/** F-202：全款预售不保存定金配置。 */
	@Test
	void saveFullPresaleClearsDepositFields() {
		GoodsPresaleConfig existing = new GoodsPresaleConfig();
		existing.setId(9L);
		existing.setCompanyId(COMPANY_ID);
		existing.setGoodsId(GOODS_ID);
		existing.setDepositMode(DEPOSIT_MODE_RATIO);
		existing.setDepositRatio(20);
		when(repository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(existing);

		Map<String, Object> p = payload(true, PRESALE_TYPE_FULL);
		p.put(FULL_START, 1799320200);
		p.put(FULL_END, 1799665800);
		p.put(END_ACTION, "offline");
		service.save(COMPANY_ID, GOODS_ID, p);

		ArgumentCaptor<GoodsPresaleConfig> captor = ArgumentCaptor.forClass(GoodsPresaleConfig.class);
		verify(repository).save(captor.capture());
		GoodsPresaleConfig saved = captor.getValue();
		assertThat(saved.getDepositMode()).isNull();
		assertThat(saved.getDepositRatio()).isNull();
		assertThat(saved.getDepositRefundable()).isFalse();
		assertThat(saved.getEndAction()).isEqualTo("offline");
	}

	/** 合法定金配置 upsert：已存在行时更新而非重复插入。 */
	@Test
	void saveValidDepositUpdatesExistingRow() {
		GoodsPresaleConfig existing = new GoodsPresaleConfig();
		existing.setId(11L);
		existing.setCompanyId(COMPANY_ID);
		existing.setGoodsId(GOODS_ID);
		existing.setFullStart(1799320200);
		existing.setFullEnd(1799665800);
		when(repository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(existing);

		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_RATIO);
		p.put(DEPOSIT_RATIO, 10);
		p.put(DEPOSIT_START, 1799320200);
		p.put(DEPOSIT_END, 1799406600);
		p.put(TAIL_START, 1799493000);
		p.put(TAIL_END, 1799665800);
		p.put(END_ACTION, "normal_sale");
		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getId()).isEqualTo(11L);
		assertThat(result.getDepositMode()).isEqualTo(DEPOSIT_MODE_RATIO);
		assertThat(result.getDepositRatio()).isEqualTo(10);
		assertThat(result.getDepositStart()).isEqualTo(1799320200);
		assertThat(result.getDepositEnd()).isEqualTo(1799406600);
		assertThat(result.getTailStart()).isEqualTo(1799493000);
		assertThat(result.getTailEnd()).isEqualTo(1799665800);
		// S3：定金切换时清空全款时间
		assertThat(result.getFullStart()).isNull();
		assertThat(result.getFullEnd()).isNull();
		assertThat(result.getCreated()).isNotNull();
		assertThat(result.getUpdated()).isNotNull();
		verify(repository).save(result);
	}

	@Test
	void saveFutureWindowReopensEndedPresale() {
		GoodsPresaleConfig existing = new GoodsPresaleConfig();
		existing.setEndStatus("ended");
		existing.setPresaleType(PRESALE_TYPE_FULL);
		when(repository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(existing);
		Map<String, Object> p = payload(true, PRESALE_TYPE_FULL);
		p.put(FULL_START, (int) Instant.now().getEpochSecond());
		p.put(FULL_END, (int) Instant.now().getEpochSecond() + 86400);
		assertThat(service.save(COMPANY_ID, GOODS_ID, p).getEndStatus()).isEqualTo("running");
	}

	@Test
	void savePastWindowKeepsEndedStatus() {
		GoodsPresaleConfig existing = new GoodsPresaleConfig();
		existing.setEndStatus("ended");
		when(repository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(existing);
		Map<String, Object> p = payload(true, PRESALE_TYPE_FULL);
		p.put(FULL_START, 100);
		p.put(FULL_END, 200);
		assertThat(service.save(COMPANY_ID, GOODS_ID, p).getEndStatus()).isEqualTo("ended");
	}

	/** end_action 非法时拒绝。 */
	@Test
	void saveWithInvalidEndActionRejected() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_FULL);
		p.put(END_ACTION, "close_all");

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("预售结束处理");
	}

	/** F-202 AC-006：全款必须同时填写全款支付开始和截止时间。 */
	@Test
	void saveFullRequiresFullTimeWindow() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_FULL);
		p.put(FULL_START, 1799320200);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("全款支付开始和截止时间");
		verify(repository, never()).save(any());
	}

	/** F-202 边界：全款开始时间等于或晚于截止时间时拒绝。 */
	@Test
	void saveFullRejectsEqualOrInvertedFullTimes() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_FULL);
		p.put(FULL_START, 1799665800);
		p.put(FULL_END, 1799665800);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("开始时间必须早于截止时间");
		verify(repository, never()).save(any());
	}

	/** F-202：全款保存时间并清空定金、尾款与退款配置（全款不展示定金/尾款/定金退款）。 */
	@Test
	void saveFullSavesTimesAndClearsDepositTailAndRefundable() {
		GoodsPresaleConfig existing = new GoodsPresaleConfig();
		existing.setId(21L);
		existing.setCompanyId(COMPANY_ID);
		existing.setGoodsId(GOODS_ID);
		existing.setPresaleType(PRESALE_TYPE_DEPOSIT);
		existing.setDepositMode(DEPOSIT_MODE_RATIO);
		existing.setDepositRatio(30);
		existing.setDepositRefundable(true);
		existing.setDepositStart(1799320200);
		existing.setDepositEnd(1799406600);
		existing.setTailStart(1799493000);
		existing.setTailEnd(1799665800);
		when(repository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(existing);

		Map<String, Object> p = payload(true, PRESALE_TYPE_FULL);
		p.put(FULL_START, 1799320200);
		p.put(FULL_END, 1799665800);
		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getFullStart()).isEqualTo(1799320200);
		assertThat(result.getFullEnd()).isEqualTo(1799665800);
		assertThat(result.getDepositMode()).isNull();
		assertThat(result.getDepositRatio()).isNull();
		assertThat(result.getDepositRefundable()).isFalse();
		assertThat(result.getDepositStart()).isNull();
		assertThat(result.getDepositEnd()).isNull();
		assertThat(result.getTailStart()).isNull();
		assertThat(result.getTailEnd()).isNull();
	}

	/** F-202 AC-004：定金支付时间必填。 */
	@Test
	void saveDepositRequiresDepositTimes() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_RATIO);
		p.put(DEPOSIT_RATIO, 20);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("定金支付开始和截止时间");
	}

	/** F-202 边界：定金开始等于或晚于截止时拒绝。 */
	@Test
	void saveDepositRejectsEqualOrInvertedDepositTimes() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_RATIO);
		p.put(DEPOSIT_RATIO, 20);
		p.put(DEPOSIT_START, 1799406600);
		p.put(DEPOSIT_END, 1799406600);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("开始时间必须早于截止时间");
	}

	/** F-202 AC-004：尾款支付时间必填。 */
	@Test
	void saveDepositRequiresTailTimes() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_RATIO);
		p.put(DEPOSIT_RATIO, 20);
		p.put(DEPOSIT_START, 1799320200);
		p.put(DEPOSIT_END, 1799406600);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("尾款支付开始和截止时间");
	}

	/** F-202 边界：尾款开始早于定金截止时拒绝。 */
	@Test
	void saveDepositRejectsTailStartBeforeDepositEnd() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_RATIO);
		p.put(DEPOSIT_RATIO, 20);
		p.put(DEPOSIT_START, 1799320200);
		p.put(DEPOSIT_END, 1799406600);
		p.put(TAIL_START, 1799406500);
		p.put(TAIL_END, 1799665800);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("尾款开始时间不得早于定金截止时间");
	}

	/** 尾款开始等于定金截止时允许（不得早于）。 */
	@Test
	void saveDepositAllowsTailStartEqualToDepositEnd() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_RATIO);
		p.put(DEPOSIT_RATIO, 20);
		p.put(DEPOSIT_START, 1799320200);
		p.put(DEPOSIT_END, 1799406600);
		p.put(TAIL_START, 1799406600);
		p.put(TAIL_END, 1799665800);

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getTailStart()).isEqualTo(1799406600);
		assertThat(result.getTailEnd()).isEqualTo(1799665800);
	}

	/** F-202 AC-003+边界：按金额收取时金额必须小于全 SKU 最低销售价（相等也拒绝）。 */
	@Test
	void saveDepositAmountNotBelowMinSkuPriceRejected() {
		when(skuPricePort.minSalePrice(COMPANY_ID, GOODS_ID)).thenReturn(5000);
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_AMOUNT);
		p.put(DEPOSIT_AMOUNT, 5000);
		p.put(DEPOSIT_START, 1799320200);
		p.put(DEPOSIT_END, 1799406600);
		p.put(TAIL_START, 1799493000);
		p.put(TAIL_END, 1799665800);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("定金金额必须小于 SKU 最低销售价");
		verify(repository, never()).save(any());
	}

	/** 按金额收取且金额低于最低销售价时保存。 */
	@Test
	void saveDepositAmountBelowMinSkuPriceSaved() {
		when(skuPricePort.minSalePrice(COMPANY_ID, GOODS_ID)).thenReturn(5000);
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_AMOUNT);
		p.put(DEPOSIT_AMOUNT, 4999);
		p.put(DEPOSIT_START, 1799320200);
		p.put(DEPOSIT_END, 1799406600);
		p.put(TAIL_START, 1799493000);
		p.put(TAIL_END, 1799665800);

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getDepositAmount()).isEqualTo(4999);
	}

	/** F-202 AC-005：未传定金可退时默认 false；显式传 true 时保存 true。 */
	@Test
	void saveDepositRefundableDefaultsFalse() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_RATIO);
		p.put(DEPOSIT_RATIO, 20);
		p.put(DEPOSIT_START, 1799320200);
		p.put(DEPOSIT_END, 1799406600);
		p.put(TAIL_START, 1799493000);
		p.put(TAIL_END, 1799665800);

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);
		assertThat(result.getDepositRefundable()).isFalse();

		p.put(DEPOSIT_REFUNDABLE, true);
		GoodsPresaleConfig second = service.save(COMPANY_ID, GOODS_ID, p);
		assertThat(second.getDepositRefundable()).isTrue();
	}

	/** 构造一份合法的定金预售基础 payload（不含发货规则）。 */
	private Map<String, Object> depositPayload() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_RATIO);
		p.put(DEPOSIT_RATIO, 20);
		p.put(DEPOSIT_START, 1799320200);
		p.put(DEPOSIT_END, 1799406600);
		p.put(TAIL_START, 1799493000);
		p.put(TAIL_END, 1799665800);
		return p;
	}

	/** F-203：发货规则枚举非法时拒绝。 */
	@Test
	void saveWithInvalidShipRuleRejected() {
		Map<String, Object> p = depositPayload();
		p.put(SHIP_RULE, "unknown");

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("发货规则不合法");
	}

	/** F-203 AC-003：全款预售禁选尾款后发货。 */
	@Test
	void saveFullWithTailDaysRuleRejected() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_FULL);
		p.put(FULL_START, 1799320200);
		p.put(FULL_END, 1799665800);
		p.put(SHIP_RULE, SHIP_RULE_TAIL_DAYS);
		p.put(SHIP_DAYS, 3);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("全款预售不支持尾款后发货");
		verify(repository, never()).save(any());
	}

	/** F-203 AC-001：指定日期发货但未填日期时拒绝。 */
	@Test
	void saveSpecifiedDateWithoutDateRejected() {
		Map<String, Object> p = depositPayload();
		p.put(SHIP_RULE, SHIP_RULE_SPECIFIED_DATE);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("请选择预计发货时间");
	}

	/** F-203 AC-004：发货日期超出 90 天窗口时拒绝。 */
	@Test
	void saveShipDateBeyond90DaysRejected() {
		Map<String, Object> p = depositPayload();
		p.put(SHIP_RULE, SHIP_RULE_SPECIFIED_DATE);
		p.put(SHIP_DATE, (int) (Instant.now().getEpochSecond() + 91 * 24 * 3600L));

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("发货日期超出 90 天范围");
	}

	/** 指定日期发货合法时保存，并清空尾款后天数。 */
	@Test
	void saveSpecifiedDateSaved() {
		int shipDate = (int) (Instant.now().getEpochSecond() + 10 * 24 * 3600L);
		Map<String, Object> p = depositPayload();
		p.put(SHIP_RULE, SHIP_RULE_SPECIFIED_DATE);
		p.put(SHIP_DATE, shipDate);

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getShipRule()).isEqualTo(SHIP_RULE_SPECIFIED_DATE);
		assertThat(result.getShipDate()).isEqualTo(shipDate);
		assertThat(result.getShipDays()).isNull();
	}

	/** F-203 AC-002/004：尾款后发货天数须 1～90（0 与 91 都拒绝）。 */
	@Test
	void saveShipDaysOutOfRangeRejected() {
		for (int days : new int[] {0, 91}) {
			Map<String, Object> p = depositPayload();
			p.put(SHIP_RULE, SHIP_RULE_TAIL_DAYS);
			p.put(SHIP_DAYS, days);

			assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
					.isInstanceOf(ResourceException.class)
					.hasMessageContaining("尾款后发货天数须为 1～90 的整数");
		}
	}

	/** 尾款后发货合法时保存，并清空指定日期。 */
	@Test
	void saveTailDaysSaved() {
		Map<String, Object> p = depositPayload();
		p.put(SHIP_RULE, SHIP_RULE_TAIL_DAYS);
		p.put(SHIP_DAYS, 3);

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getShipRule()).isEqualTo(SHIP_RULE_TAIL_DAYS);
		assertThat(result.getShipDays()).isEqualTo(3);
		assertThat(result.getShipDate()).isNull();
	}

	/** 未提交 ship_rule 时保留库中已有值。 */
	@Test
	void saveShipRuleAbsentKeepsExisting() {
		GoodsPresaleConfig existing = new GoodsPresaleConfig();
		existing.setId(31L);
		existing.setCompanyId(COMPANY_ID);
		existing.setGoodsId(GOODS_ID);
		existing.setShipRule(SHIP_RULE_TAIL_DAYS);
		existing.setShipDays(5);
		when(repository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(existing);

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, depositPayload());

		assertThat(result.getShipRule()).isEqualTo(SHIP_RULE_TAIL_DAYS);
		assertThat(result.getShipDays()).isEqualTo(5);
	}

	/** 全款预售指定日期发货合法时保存。 */
	@Test
	void saveFullWithSpecifiedDateSaved() {
		Map<String, Object> p = payload(true, PRESALE_TYPE_FULL);
		p.put(FULL_START, 1799320200);
		p.put(FULL_END, 1799665800);
		p.put(SHIP_RULE, SHIP_RULE_SPECIFIED_DATE);
		p.put(SHIP_DATE, (int) (Instant.now().getEpochSecond() + 10 * 24 * 3600L));

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getShipRule()).isEqualTo(SHIP_RULE_SPECIFIED_DATE);
		assertThat(result.getShipDate()).isNotNull();
	}

	/** F-204 AC-001：开启限购但未填数量时拒绝。 */
	@Test
	void saveLimitEnabledWithoutNumRejected() {
		Map<String, Object> p = depositPayload();
		p.put(LIMIT_ENABLED, true);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("请输入限购数量");
	}

	/** F-204：限购数量须 1～9999（0 与 10000 都拒绝）。 */
	@Test
	void saveLimitNumOutOfRangeRejected() {
		for (int num : new int[] {0, 10000}) {
			Map<String, Object> p = depositPayload();
			p.put(LIMIT_ENABLED, true);
			p.put(LIMIT_NUM, num);

			assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
					.isInstanceOf(ResourceException.class)
					.hasMessageContaining("限购数量须为 1～9999 的整数");
		}
	}

	/** 限购合法时保存数量。 */
	@Test
	void saveLimitSaved() {
		Map<String, Object> p = depositPayload();
		p.put(LIMIT_ENABLED, true);
		p.put(LIMIT_NUM, 5);

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getLimitEnabled()).isTrue();
		assertThat(result.getLimitNum()).isEqualTo(5);
	}

	/** F-204 AC-002：特定用户购买开启但未选会员等级时拒绝。 */
	@Test
	void saveSpecialUserWithoutGradesRejected() {
		Map<String, Object> p = depositPayload();
		p.put(SPECIAL_USER_ONLY, true);

		assertThatThrownBy(() -> service.save(COMPANY_ID, GOODS_ID, p))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("请选择允许购买的会员等级");
	}

	/** 特定用户购买合法时保存会员等级 JSON；关闭时不要求等级。 */
	@Test
	void saveSpecialUserWithGradesSaved() {
		Map<String, Object> p = depositPayload();
		p.put(SPECIAL_USER_ONLY, true);
		p.put(GRADE_IDS, List.of(101, 103));

		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getSpecialUserOnly()).isTrue();
		assertThat(result.getGradeIds()).isEqualTo("[101,103]");

		Map<String, Object> off = depositPayload();
		off.put(SPECIAL_USER_ONLY, false);
		GoodsPresaleConfig second = service.save(COMPANY_ID, GOODS_ID, off);
		assertThat(second.getSpecialUserOnly()).isFalse();
	}

	/** F-209 AC-002：开启预售时同事务清理推荐关系；关闭开关时不清理。 */
	@Test
	void saveEnabledTriggersRecommendCleanupAndDisabledDoesNot() {
		Map<String, Object> on = depositPayload();
		service.save(COMPANY_ID, GOODS_ID, on, 77L);
		verify(recommendMutex).removeAllRecommendRelations(COMPANY_ID, GOODS_ID, 77L);

		Map<String, Object> off = new HashMap<>();
		off.put(ENABLED, false);
		service.save(COMPANY_ID, GOODS_ID, off, 77L);
		verify(recommendMutex, times(1)).removeAllRecommendRelations(eq(COMPANY_ID), eq(GOODS_ID), eq(77L));
	}
}
