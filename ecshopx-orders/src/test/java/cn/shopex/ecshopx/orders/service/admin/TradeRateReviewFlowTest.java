package cn.shopex.ecshopx.orders.service.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.TradeRate;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewStatus;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateReviewSettingMapper;
import cn.shopex.ecshopx.orders.service.front.wxapp.TradeRateReviewJudge;
import cn.shopex.ecshopx.orders.service.front.wxapp.TradeRateTagApplyService;
import cn.shopex.ecshopx.orders.service.front.wxapp.WxappTradeRateResubmitService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("商品评价审核状态流转（ECX-11798）")
class TradeRateReviewFlowTest {

	private static final long COMPANY_ID = 1L;
	private static final long RATE_ID = 100L;
	private static final long USER_ID = 200L;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), TradeRate.class);
	}

	private static TradeRate rate(String status, int resubmitCount, int picNum) {
		TradeRate rate = new TradeRate();
		rate.setRateId(RATE_ID);
		rate.setCompanyId(COMPANY_ID);
		rate.setUserId(USER_ID);
		rate.setDisabled(false);
		rate.setReviewStatus(status);
		rate.setResubmitCount(resubmitCount);
		rate.setRatePicNum(picNum);
		rate.setIsTop(false);
		return rate;
	}

	private static TradeRateMapper mapperReturning(TradeRate rate) {
		TradeRateMapper mapper = mock(TradeRateMapper.class);
		when(mapper.selectOne(any())).thenReturn(rate);
		when(mapper.update(any(), any())).thenReturn(1);
		return mapper;
	}

	private static WxappTradeRateResubmitService resubmitService(TradeRateMapper mapper) {
		TradeRateReviewSettingMapper settingMapper = mock(TradeRateReviewSettingMapper.class);
		when(settingMapper.selectById(COMPANY_ID)).thenReturn(null);
		TradeRateLexiconMapper lexiconMapper = mock(TradeRateLexiconMapper.class);
		when(lexiconMapper.selectList(any())).thenReturn(List.of());
		return new WxappTradeRateResubmitService(
				mapper,
				new TradeRateReviewJudge(settingMapper, lexiconMapper),
				mock(TradeRateTagApplyService.class));
	}

	@Test
	@DisplayName("审核通过：PENDING → PUBLISHED")
	void approve_pending_publishes() {
		TradeRateAdminReviewService service =
				new TradeRateAdminReviewService(mapperReturning(rate(TradeRateReviewStatus.PENDING, 0, 0)));

		Map<String, Object> row = service.approve(COMPANY_ID, RATE_ID);

		assertThat(row.get("review_status")).isEqualTo(TradeRateReviewStatus.PUBLISHED);
	}

	@Test
	@DisplayName("审核通过：已发布不可重复通过")
	void approve_published_rejected() {
		TradeRateAdminReviewService service =
				new TradeRateAdminReviewService(mapperReturning(rate(TradeRateReviewStatus.PUBLISHED, 0, 0)));

		assertThatThrownBy(() -> service.approve(COMPANY_ID, RATE_ID))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("仅待审核");
	}

	@Test
	@DisplayName("驳回：理由必填")
	void reject_blankReason_rejected() {
		TradeRateAdminReviewService service =
				new TradeRateAdminReviewService(mapperReturning(rate(TradeRateReviewStatus.PENDING, 0, 0)));

		assertThatThrownBy(() -> service.reject(COMPANY_ID, RATE_ID, " "))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("驳回理由必填");
	}

	@Test
	@DisplayName("驳回：PENDING → REJECTED 并保留理由")
	void reject_pending_withReason() {
		TradeRateAdminReviewService service =
				new TradeRateAdminReviewService(mapperReturning(rate(TradeRateReviewStatus.PENDING, 0, 0)));

		Map<String, Object> row = service.reject(COMPANY_ID, RATE_ID, "图片不清晰");

		assertThat(row.get("review_status")).isEqualTo(TradeRateReviewStatus.REJECTED);
		assertThat(row.get("reject_reason")).isEqualTo("图片不清晰");
	}

	@Test
	@DisplayName("下架清置顶，重新发布直接上线")
	void offline_then_republish() {
		TradeRate published = rate(TradeRateReviewStatus.PUBLISHED, 0, 1);
		published.setIsTop(true);
		published.setTopTime(123);
		TradeRateAdminReviewService service = new TradeRateAdminReviewService(mapperReturning(published));

		Map<String, Object> offline = service.offline(COMPANY_ID, RATE_ID);
		assertThat(offline.get("review_status")).isEqualTo(TradeRateReviewStatus.OFFLINE);
		assertThat(offline.get("is_top")).isEqualTo(false);

		Map<String, Object> republished = service.republish(COMPANY_ID, RATE_ID);
		assertThat(republished.get("review_status")).isEqualTo(TradeRateReviewStatus.PUBLISHED);
	}

	@Test
	@DisplayName("置顶：无图评价不可置顶，带图可置顶")
	void setTop_requiresPics() {
		TradeRateAdminReviewService noPicService =
				new TradeRateAdminReviewService(mapperReturning(rate(TradeRateReviewStatus.PUBLISHED, 0, 0)));
		assertThatThrownBy(() -> noPicService.setTop(COMPANY_ID, RATE_ID, true))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("仅带图片");

		TradeRateAdminReviewService picService =
				new TradeRateAdminReviewService(mapperReturning(rate(TradeRateReviewStatus.PUBLISHED, 0, 2)));
		Map<String, Object> row = picService.setTop(COMPANY_ID, RATE_ID, true);
		assertThat(row.get("is_top")).isEqualTo(true);
		assertThat(row.get("top_time")).isNotNull();
	}

	@Test
	@DisplayName("用户重提：REJECTED 第 3 次重提回到 PENDING 且次数到 3")
	void resubmit_thirdTime_goesPending() {
		WxappTradeRateResubmitService service =
				resubmitService(mapperReturning(rate(TradeRateReviewStatus.REJECTED, 2, 0)));

		Map<String, Object> row =
				service.resubmit(COMPANY_ID, USER_ID, Map.of("rate_id", RATE_ID, "content", "修改后的评价"));

		assertThat(row.get("review_status")).isEqualTo(TradeRateReviewStatus.PENDING);
		assertThat(row.get("resubmit_count")).isEqualTo(3);
	}

	@Test
	@DisplayName("用户重提：次数用尽终态拦截；非驳回状态拦截")
	void resubmit_exhaustedOrNotRejected_rejected() {
		WxappTradeRateResubmitService exhaustedService =
				resubmitService(mapperReturning(rate(TradeRateReviewStatus.REJECTED, 3, 0)));
		assertThatThrownBy(
						() ->
								exhaustedService.resubmit(
										COMPANY_ID, USER_ID, Map.of("rate_id", RATE_ID, "content", "再次修改")))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("已超过最大重新提交次数");

		WxappTradeRateResubmitService publishedService =
				resubmitService(mapperReturning(rate(TradeRateReviewStatus.PUBLISHED, 0, 0)));
		assertThatThrownBy(
						() ->
								publishedService.resubmit(
										COMPANY_ID, USER_ID, Map.of("rate_id", RATE_ID, "content", "改已发布")))
				.isInstanceOf(ResourceException.class)
				.hasMessageContaining("仅已驳回");
	}
}
