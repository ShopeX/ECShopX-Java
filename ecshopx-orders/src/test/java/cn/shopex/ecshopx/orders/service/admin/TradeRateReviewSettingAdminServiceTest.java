package cn.shopex.ecshopx.orders.service.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewSetting;
import cn.shopex.ecshopx.orders.mapper.TradeRateReviewSettingMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@DisplayName("评价审核设置管理端读写（ECX-11830）")
class TradeRateReviewSettingAdminServiceTest {

	private static final long COMPANY_ID = 1L;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, TradeRateReviewSetting.class);
	}

	@Test
	void get_missingReturnsDefaultsWithoutInsert() {
		TradeRateReviewSettingMapper mapper = mock(TradeRateReviewSettingMapper.class);
		when(mapper.selectById(COMPANY_ID)).thenReturn(null);
		TradeRateReviewSettingAdminService service = new TradeRateReviewSettingAdminService(mapper);

		Map<String, Object> data = service.get(COMPANY_ID);

		assertThat(data.get("global_review_enabled")).isEqualTo(true);
		assertThat(data.get("reject_enabled")).isEqualTo(true);
		assertThat(data.get("sensitive_enabled")).isEqualTo(true);
		assertThat(data.get("low_star_enabled")).isEqualTo(true);
		assertThat(data.get("low_star_threshold")).isEqualTo(2);
		assertThat(data.get("image_enabled")).isEqualTo(true);
		assertThat(data.get("updated")).isNull();
		verify(mapper, never()).insert(any(TradeRateReviewSetting.class));
	}

	@Test
	void get_savedEchoesThreshold() {
		TradeRateReviewSettingMapper mapper = mock(TradeRateReviewSettingMapper.class);
		when(mapper.selectById(COMPANY_ID)).thenReturn(saved(false, 3, 100));
		TradeRateReviewSettingAdminService service = new TradeRateReviewSettingAdminService(mapper);

		Map<String, Object> data = service.get(COMPANY_ID);

		assertThat(data.get("global_review_enabled")).isEqualTo(false);
		assertThat(data.get("low_star_threshold")).isEqualTo(3);
		assertThat(data.get("updated")).isEqualTo(100);
	}

	@Test
	void save_insertsAndEchoesThreshold() {
		TradeRateReviewSettingMapper mapper = mock(TradeRateReviewSettingMapper.class);
		when(mapper.selectById(COMPANY_ID)).thenReturn(null, saved(false, 2, 200));
		when(mapper.insert(any(TradeRateReviewSetting.class))).thenReturn(1);
		TradeRateReviewSettingAdminService service = new TradeRateReviewSettingAdminService(mapper);

		Map<String, Object> data = service.save(COMPANY_ID, body(false, 2));

		ArgumentCaptor<TradeRateReviewSetting> captor = ArgumentCaptor.forClass(TradeRateReviewSetting.class);
		verify(mapper).insert(captor.capture());
		assertThat(captor.getValue().getCompanyId()).isEqualTo(COMPANY_ID);
		assertThat(captor.getValue().getLowStarThreshold()).isEqualTo(2);
		assertThat(captor.getValue().getGlobalReviewEnabled()).isFalse();
		assertThat(data.get("low_star_threshold")).isEqualTo(2);
		assertThat(data.get("updated")).isEqualTo(200);
	}

	@Test
	void save_updatesExistingThreshold() {
		TradeRateReviewSettingMapper mapper = mock(TradeRateReviewSettingMapper.class);
		TradeRateReviewSetting existing = saved(true, 2, 10);
		when(mapper.selectById(COMPANY_ID)).thenReturn(existing, saved(false, 4, 300));
		when(mapper.updateById(any(TradeRateReviewSetting.class))).thenReturn(1);
		TradeRateReviewSettingAdminService service = new TradeRateReviewSettingAdminService(mapper);

		Map<String, Object> data = service.save(COMPANY_ID, body(false, 4));

		ArgumentCaptor<TradeRateReviewSetting> captor = ArgumentCaptor.forClass(TradeRateReviewSetting.class);
		verify(mapper).updateById(captor.capture());
		assertThat(captor.getValue().getLowStarThreshold()).isEqualTo(4);
		assertThat(data.get("low_star_threshold")).isEqualTo(4);
		verify(mapper, never()).insert(any(TradeRateReviewSetting.class));
	}

	@Test
	void save_invalidThresholdRejected() {
		TradeRateReviewSettingMapper mapper = mock(TradeRateReviewSettingMapper.class);
		TradeRateReviewSettingAdminService service = new TradeRateReviewSettingAdminService(mapper);
		assertThatThrownBy(() -> service.save(COMPANY_ID, body(true, 0)))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("低星阈值无效");
		assertThatThrownBy(() -> service.save(COMPANY_ID, body(true, 6)))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("低星阈值无效");
		verify(mapper, never()).insert(any(TradeRateReviewSetting.class));
	}

	@Test
	void save_missingThresholdRejected() {
		TradeRateReviewSettingMapper mapper = mock(TradeRateReviewSettingMapper.class);
		TradeRateReviewSettingAdminService service = new TradeRateReviewSettingAdminService(mapper);
		Map<String, Object> body = body(true, 2);
		body.remove("low_star_threshold");
		assertThatThrownBy(() -> service.save(COMPANY_ID, body))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("低星阈值无效");
		verify(mapper, never()).insert(any(TradeRateReviewSetting.class));
	}

	@Test
	void save_missingSwitchRejected() {
		TradeRateReviewSettingMapper mapper = mock(TradeRateReviewSettingMapper.class);
		TradeRateReviewSettingAdminService service = new TradeRateReviewSettingAdminService(mapper);
		Map<String, Object> body = body(true, 2);
		body.remove("reject_enabled");
		assertThatThrownBy(() -> service.save(COMPANY_ID, body))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("审核设置参数无效");
	}

	private static Map<String, Object> body(boolean global, int threshold) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("global_review_enabled", global);
		m.put("reject_enabled", true);
		m.put("sensitive_enabled", true);
		m.put("low_star_enabled", true);
		m.put("low_star_threshold", threshold);
		m.put("image_enabled", true);
		return m;
	}

	private static TradeRateReviewSetting saved(boolean global, int threshold, int updated) {
		TradeRateReviewSetting row = new TradeRateReviewSetting();
		row.setCompanyId(COMPANY_ID);
		row.setGlobalReviewEnabled(global);
		row.setRejectEnabled(true);
		row.setSensitiveEnabled(true);
		row.setLowStarEnabled(true);
		row.setLowStarThreshold(threshold);
		row.setImageEnabled(true);
		row.setCreated(1);
		row.setUpdated(updated);
		return row;
	}
}
