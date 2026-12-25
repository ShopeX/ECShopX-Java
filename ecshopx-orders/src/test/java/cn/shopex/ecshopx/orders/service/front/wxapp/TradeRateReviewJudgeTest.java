package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.TradeRateLexicon;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconType;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewSetting;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewStatus;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateReviewSettingMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("评价提交审核判定（ECX-11826）")
class TradeRateReviewJudgeTest {

	private static final long COMPANY_ID = 1L;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, TradeRateReviewSetting.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateLexicon.class);
	}

	@Test
	void missingSetting_globalOn_alwaysPending() {
		TradeRateReviewJudge judge = judge(null, List.of(word("坏词", TradeRateLexiconType.FORBIDDEN)));
		assertThat(judge.decideStatus(COMPANY_ID, "含坏词", 1, true))
				.isEqualTo(TradeRateReviewStatus.PENDING);
		judge.assertSubmitAllowed(COMPANY_ID, List.of("含坏词"));
	}

	@Test
	void globalOff_forbiddenRejectsWholeSubmit() {
		TradeRateReviewSetting setting = setting(false, true, true, true, 2, true);
		TradeRateReviewJudge judge = judge(setting, List.of(word("坏词", TradeRateLexiconType.FORBIDDEN)));
		assertThatThrownBy(() -> judge.assertSubmitAllowed(COMPANY_ID, List.of("好评", "这句有坏词")))
				.isInstanceOf(ResourceException.class)
				.hasMessage("评价包含禁用词，无法提交");
	}

	@Test
	void globalOff_sensitiveLowStarOrImage_pending() {
		TradeRateReviewSetting setting = setting(false, true, true, true, 2, true);
		TradeRateReviewJudge judge =
				judge(setting, List.of(word("敏感", TradeRateLexiconType.SENSITIVE)));
		assertThat(judge.decideStatus(COMPANY_ID, "普通评价", 5, false))
				.isEqualTo(TradeRateReviewStatus.PUBLISHED);
		assertThat(judge.decideStatus(COMPANY_ID, "含敏感内容", 5, false))
				.isEqualTo(TradeRateReviewStatus.PENDING);
		assertThat(judge.decideStatus(COMPANY_ID, "普通评价", 2, false))
				.isEqualTo(TradeRateReviewStatus.PENDING);
		assertThat(judge.decideStatus(COMPANY_ID, "普通评价", 5, true))
				.isEqualTo(TradeRateReviewStatus.PENDING);
	}

	@Test
	void globalOff_allRulesOff_publishesEvenWithHits() {
		TradeRateReviewSetting setting = setting(false, false, false, false, 2, false);
		TradeRateReviewJudge judge =
				judge(
						setting,
						List.of(
								word("坏词", TradeRateLexiconType.FORBIDDEN),
								word("敏感", TradeRateLexiconType.SENSITIVE)));
		judge.assertSubmitAllowed(COMPANY_ID, List.of("坏词敏感"));
		assertThat(judge.decideStatus(COMPANY_ID, "坏词敏感", 1, true))
				.isEqualTo(TradeRateReviewStatus.PUBLISHED);
	}

	@Test
	void forbiddenMatch_normalizesWhitespaceCaseAndFullwidth() {
		TradeRateReviewSetting setting = setting(false, true, false, false, 2, false);
		TradeRateReviewJudge judge = judge(setting, List.of(word("Bad", TradeRateLexiconType.FORBIDDEN)));
		assertThatThrownBy(() -> judge.assertSubmitAllowed(COMPANY_ID, List.of("ＢＡＤ 词")))
				.isInstanceOf(ResourceException.class)
				.hasMessage("评价包含禁用词，无法提交");
	}

	private static TradeRateReviewJudge judge(TradeRateReviewSetting setting, List<TradeRateLexicon> words) {
		TradeRateReviewSettingMapper settingMapper = mock(TradeRateReviewSettingMapper.class);
		when(settingMapper.selectById(COMPANY_ID)).thenReturn(setting);
		TradeRateLexiconMapper lexiconMapper = mock(TradeRateLexiconMapper.class);
		when(lexiconMapper.selectList(any())).thenReturn(words);
		return new TradeRateReviewJudge(settingMapper, lexiconMapper);
	}

	private static TradeRateReviewSetting setting(
			boolean global,
			boolean reject,
			boolean sensitive,
			boolean lowStar,
			int threshold,
			boolean image) {
		TradeRateReviewSetting row = new TradeRateReviewSetting();
		row.setCompanyId(COMPANY_ID);
		row.setGlobalReviewEnabled(global);
		row.setRejectEnabled(reject);
		row.setSensitiveEnabled(sensitive);
		row.setLowStarEnabled(lowStar);
		row.setLowStarThreshold(threshold);
		row.setImageEnabled(image);
		return row;
	}

	private static TradeRateLexicon word(String name, String type) {
		TradeRateLexicon row = new TradeRateLexicon();
		row.setCompanyId(COMPANY_ID);
		row.setWordName(name);
		row.setWordType(type);
		return row;
	}
}
