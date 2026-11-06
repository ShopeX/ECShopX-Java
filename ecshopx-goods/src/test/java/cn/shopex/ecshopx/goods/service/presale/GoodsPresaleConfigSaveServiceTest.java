package cn.shopex.ecshopx.goods.service.presale;

import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_MODE;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_MODE_AMOUNT;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_MODE_RATIO;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.DEPOSIT_RATIO;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.ENABLED;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.END_ACTION;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.PRESALE_TYPE;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.PRESALE_TYPE_DEPOSIT;
import static cn.shopex.ecshopx.goods.service.presale.GoodsPresaleConfigKeys.PRESALE_TYPE_FULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-10814 / F-201 商品预售配置保存校验。 */
@ExtendWith(MockitoExtension.class)
class GoodsPresaleConfigSaveServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long GOODS_ID = 2002L;

	@Mock GoodsPresaleConfigRepository repository;

	GoodsPresaleConfigSaveService service;

	@BeforeEach
	void setUp() {
		service = new GoodsPresaleConfigSaveService(repository);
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
		when(repository.findByCompanyAndGoods(COMPANY_ID, GOODS_ID)).thenReturn(existing);

		Map<String, Object> p = payload(true, PRESALE_TYPE_DEPOSIT);
		p.put(DEPOSIT_MODE, DEPOSIT_MODE_RATIO);
		p.put(DEPOSIT_RATIO, 10);
		p.put(END_ACTION, "normal_sale");
		GoodsPresaleConfig result = service.save(COMPANY_ID, GOODS_ID, p);

		assertThat(result.getId()).isEqualTo(11L);
		assertThat(result.getDepositMode()).isEqualTo(DEPOSIT_MODE_RATIO);
		assertThat(result.getDepositRatio()).isEqualTo(10);
		assertThat(result.getCreated()).isNotNull();
		assertThat(result.getUpdated()).isNotNull();
		verify(repository).save(result);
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
}
