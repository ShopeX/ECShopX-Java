package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.orders.domain.TradeRate;
import cn.shopex.ecshopx.orders.domain.TradeRateReply;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewStatus;
import cn.shopex.ecshopx.orders.mapper.TradeRateMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateReplyMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@DisplayName("我的评价列表 GET /rate/mine（ECX-11826）")
class WxappTradeRateMyListServiceTest {

	private static final long COMPANY_ID = 38L;
	private static final long USER_ID = 200L;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, TradeRate.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateReply.class);
	}

	@Test
	@DisplayName("只查本人未删除评价，卡片带审核状态与商品名")
	void listsOwnRatesWithReviewFields() {
		TradeRate pending = rate(11L, TradeRateReviewStatus.PENDING, "normal", 101L);
		pending.setRejectReason("");
		pending.setResubmitCount(0);
		TradeRate rejected = rate(12L, TradeRateReviewStatus.REJECTED, "normal", 102L);
		rejected.setRejectReason("图片不清晰");
		rejected.setResubmitCount(3);

		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		TradeRateReplyMapper replyMapper = mock(TradeRateReplyMapper.class);
		stubPage(rateMapper, List.of(pending, rejected), 2L);
		when(rateMapper.selectGoodsItemNameByItemIdAndCompanyId(101L, COMPANY_ID)).thenReturn("耳机");
		when(rateMapper.selectGoodsItemNameByItemIdAndCompanyId(102L, COMPANY_ID)).thenReturn("音箱");
		when(replyMapper.selectList(any())).thenReturn(List.of());

		Map<String, Object> data = service(rateMapper, replyMapper).listMyRates(COMPANY_ID, USER_ID, 1, 10);

		assertThat(data.get("total_count")).isEqualTo(2L);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) data.get("list");
		assertThat(list).hasSize(2);
		assertThat(list.get(0).get("rate_id")).isEqualTo(11L);
		assertThat(list.get(0).get("review_status")).isEqualTo(TradeRateReviewStatus.PENDING);
		assertThat(list.get(0).get("item_name")).isEqualTo("耳机");
		assertThat(list.get(0).get("latest_seller_reply")).isNull();
		assertThat(list.get(1).get("review_status")).isEqualTo(TradeRateReviewStatus.REJECTED);
		assertThat(list.get(1).get("reject_reason")).isEqualTo("图片不清晰");
		assertThat(list.get(1).get("resubmit_exhausted")).isEqualTo(true);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<Wrapper<TradeRate>> captor = ArgumentCaptor.forClass(Wrapper.class);
		verify(rateMapper).selectCount(captor.capture());
		String sql = captor.getValue().getSqlSegment();
		assertThat(sql).contains("user_id");
		assertThat(sql).contains("company_id");
		assertThat(sql).contains("disabled");
		assertThat(sql).doesNotContain("review_status");
	}

	@Test
	@DisplayName("卡片露出最近一条商家回复，买家回复不算")
	void latestSellerReplyIgnoresBuyerAndPicksNewestSeller() {
		TradeRate published = rate(21L, TradeRateReviewStatus.PUBLISHED, "normal", 201L);
		published.setIsReply(true);
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		TradeRateReplyMapper replyMapper = mock(TradeRateReplyMapper.class);
		stubPage(rateMapper, List.of(published), 1L);
		when(rateMapper.selectGoodsItemNameByItemIdAndCompanyId(201L, COMPANY_ID)).thenReturn("耳机");
		when(replyMapper.selectList(any()))
				.thenReturn(
						List.of(
								reply(1L, 21L, "buyer", "用户追问", 10),
								reply(2L, 21L, "seller", "旧回复", 20),
								reply(3L, 21L, "seller", "新回复", 30)));

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list =
				(List<Map<String, Object>>)
						service(rateMapper, replyMapper).listMyRates(COMPANY_ID, USER_ID, 1, 10).get("list");
		Map<String, Object> row = list.get(0);

		assertThat(row.get("is_reply")).isEqualTo(true);
		@SuppressWarnings("unchecked")
		Map<String, Object> replyCount = (Map<String, Object>) row.get("reply");
		assertThat(replyCount.get("total_count")).isEqualTo(3);
		@SuppressWarnings("unchecked")
		Map<String, Object> latest = (Map<String, Object>) row.get("latest_seller_reply");
		assertThat(latest.get("reply_id")).isEqualTo(3L);
		assertThat(latest.get("content")).isEqualTo("新回复");
		assertThat(latest.get("role")).isEqualTo("seller");
		assertThat(latest.get("username")).isEqualTo("管理员回复");
		assertThat(latest.get("created")).isEqualTo(30);
	}

	@Test
	@DisplayName("同一秒多条商家回复取 reply_id 更大的一条")
	void latestSellerReplyTieBreaksByReplyId() {
		TradeRate published = rate(22L, TradeRateReviewStatus.PUBLISHED, "normal", 201L);
		published.setIsReply(true);
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		TradeRateReplyMapper replyMapper = mock(TradeRateReplyMapper.class);
		stubPage(rateMapper, List.of(published), 1L);
		when(rateMapper.selectGoodsItemNameByItemIdAndCompanyId(201L, COMPANY_ID)).thenReturn("耳机");
		when(replyMapper.selectList(any()))
				.thenReturn(
						List.of(
								reply(8L, 22L, "seller", "同秒旧", 40),
								reply(9L, 22L, "seller", "同秒新", 40)));

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list =
				(List<Map<String, Object>>)
						service(rateMapper, replyMapper).listMyRates(COMPANY_ID, USER_ID, 1, 10).get("list");
		@SuppressWarnings("unchecked")
		Map<String, Object> latest = (Map<String, Object>) list.get(0).get("latest_seller_reply");
		assertThat(latest.get("reply_id")).isEqualTo(9L);
		assertThat(latest.get("content")).isEqualTo("同秒新");
	}

	@Test
	@DisplayName("积分商城评价按 pointsmall 取商品名")
	void pointsmallUsesPointsmallItemName() {
		TradeRate rate = rate(31L, TradeRateReviewStatus.OFFLINE, "pointsmall", 301L);
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		TradeRateReplyMapper replyMapper = mock(TradeRateReplyMapper.class);
		stubPage(rateMapper, List.of(rate), 1L);
		when(rateMapper.selectPointsmallItemNameByItemIdAndCompanyId(301L, COMPANY_ID)).thenReturn("积分杯");
		when(replyMapper.selectList(any())).thenReturn(List.of());

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list =
				(List<Map<String, Object>>)
						service(rateMapper, replyMapper).listMyRates(COMPANY_ID, USER_ID, 1, 10).get("list");

		assertThat(list.get(0).get("item_name")).isEqualTo("积分杯");
		assertThat(list.get(0).get("order_type")).isEqualTo("pointsmall");
		assertThat(list.get(0).get("review_status")).isEqualTo(TradeRateReviewStatus.OFFLINE);
		verify(rateMapper, never()).selectGoodsItemNameByItemIdAndCompanyId(any(Long.class), eq(COMPANY_ID));
	}

	@Test
	@DisplayName("无评价时不查回复")
	void emptyListSkipsReplyQuery() {
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		TradeRateReplyMapper replyMapper = mock(TradeRateReplyMapper.class);
		stubPage(rateMapper, List.of(), 0L);

		Map<String, Object> data = service(rateMapper, replyMapper).listMyRates(COMPANY_ID, USER_ID, 1, 10);

		assertThat(data.get("total_count")).isEqualTo(0L);
		assertThat(data.get("list")).isEqualTo(List.of());
		verify(replyMapper, never()).selectList(any());
	}

	private static WxappTradeRateMyListService service(
			TradeRateMapper rateMapper, TradeRateReplyMapper replyMapper) {
		return new WxappTradeRateMyListService(rateMapper, replyMapper);
	}

	@SuppressWarnings("unchecked")
	private static void stubPage(TradeRateMapper mapper, List<TradeRate> records, long total) {
		when(mapper.selectCount(any())).thenReturn(total);
		when(mapper.selectPage(any(Page.class), any()))
				.thenAnswer(
						invocation -> {
							Page<TradeRate> page = invocation.getArgument(0);
							page.setRecords(records);
							return page;
						});
	}

	private static TradeRate rate(long rateId, String status, String orderType, long itemId) {
		TradeRate rate = new TradeRate();
		rate.setRateId(rateId);
		rate.setCompanyId(COMPANY_ID);
		rate.setUserId(USER_ID);
		rate.setItemId(itemId);
		rate.setGoodsId(itemId);
		rate.setOrderId("O" + rateId);
		rate.setOrderType(orderType);
		rate.setItemSpecDesc("黑色");
		rate.setStar(5);
		rate.setContent("很好");
		rate.setRatePic("");
		rate.setRatePicNum(0);
		rate.setAnonymous(false);
		rate.setIsReply(false);
		rate.setDisabled(false);
		rate.setCreated(100);
		rate.setReviewStatus(status);
		rate.setRejectReason("");
		rate.setResubmitCount(0);
		return rate;
	}

	private static TradeRateReply reply(long replyId, long rateId, String role, String content, int created) {
		TradeRateReply row = new TradeRateReply();
		row.setReplyId(replyId);
		row.setRateId(rateId);
		row.setCompanyId(COMPANY_ID);
		row.setRole(role);
		row.setContent(content);
		row.setCreated(created);
		row.setOperatorId("seller".equals(role) ? 9L : null);
		return row;
	}
}
