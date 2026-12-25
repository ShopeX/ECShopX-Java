package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.members.service.account.MemberAccountService;
import cn.shopex.ecshopx.orders.domain.TradeRate;
import cn.shopex.ecshopx.orders.domain.TradeRateLexicon;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconGoods;
import cn.shopex.ecshopx.orders.domain.TradeRateReply;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewStatus;
import cn.shopex.ecshopx.orders.domain.TradeRateTagRel;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconGoodsMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateReplyMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateTagRelMapper;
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
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

@DisplayName("C端评价列表与汇总（ECX-11825）")
class WxappTradeRateListServiceTest {

	private static final long COMPANY_ID = 38L;
	private static final long ITEM_ID = 1001L;
	private static final long GOODS_ID = 501L;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, TradeRate.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateReply.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateTagRel.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateLexicon.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateLexiconGoods.class);
	}

	@Test
	@DisplayName("列表行返回 is_top，默认推荐顺序含置顶")
	void listReturnsIsTopAndDefaultRecommendSort() {
		TradeRate top = published(11L, 5, true);
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		stubItem(rateMapper);
		stubPage(rateMapper, List.of(top), 1L);
		TradeRateReplyMapper replyMapper = mock(TradeRateReplyMapper.class);
		when(replyMapper.selectCount(any())).thenReturn(0L);

		@SuppressWarnings("unchecked")
		Map<String, Object> data =
				(Map<String, Object>)
						service(rateMapper, replyMapper)
								.getRateList(COMPANY_ID, ITEM_ID, 1, 20, null, null, null, null);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> list = (List<Map<String, Object>>) data.get("list");
		assertThat(list.get(0).get("is_top")).isEqualTo(true);

		@SuppressWarnings("unchecked")
		ArgumentCaptor<Wrapper<TradeRate>> captor = ArgumentCaptor.forClass(Wrapper.class);
		org.mockito.Mockito.verify(rateMapper).selectCount(captor.capture());
		String sql = captor.getValue().getSqlSegment();
		assertThat(sql).contains("is_top");
		assertThat(sql).contains("created");
		assertThat(sql).contains("star");
	}

	@Test
	@DisplayName("latest / star_desc / star_asc 都先置顶，非法 sort 回退推荐")
	void sortModesKeepTopThenFallback() {
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		stubItem(rateMapper);
		stubPage(rateMapper, List.of(), 0L);
		WxappTradeRateListService svc = service(rateMapper, mock(TradeRateReplyMapper.class));

		svc.getRateList(COMPANY_ID, ITEM_ID, 1, 20, null, "latest", null, null);
		assertThat(lastCountSql(rateMapper)).contains("is_top").contains("created");

		svc.getRateList(COMPANY_ID, ITEM_ID, 1, 20, null, "star_asc", null, null);
		assertThat(lastCountSql(rateMapper)).contains("is_top").contains("star");

		svc.getRateList(COMPANY_ID, ITEM_ID, 1, 20, null, "nope", null, null);
		assertThat(lastCountSql(rateMapper)).contains("content_len");
	}

	@Test
	@DisplayName("has_pic 与 lexicon_id 同时过滤；非法 lexicon_id 当没传")
	void filtersHasPicAndLexicon() {
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		stubItem(rateMapper);
		stubPage(rateMapper, List.of(), 0L);
		WxappTradeRateListService svc = service(rateMapper, mock(TradeRateReplyMapper.class));

		svc.getRateList(COMPANY_ID, ITEM_ID, 1, 20, null, null, "1", "9");
		String sql = lastCountSql(rateMapper);
		assertThat(sql).contains("rate_pic_num");
		assertThat(sql).contains("trade_rate_tag_rel");
		assertThat(sql).contains("lexicon_id");

		svc.getRateList(COMPANY_ID, ITEM_ID, 1, 20, null, null, "true", "abc");
		String ignored = lastCountSql(rateMapper);
		assertThat(ignored).contains("rate_pic_num");
		assertThat(ignored).doesNotContain("trade_rate_tag_rel");
	}

	@Test
	@DisplayName("商品不存在时列表仍返回空数组")
	void missingItemListReturnsEmptyArray() {
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		when(rateMapper.selectItemsRowMapByItemIdAndCompanyId(ITEM_ID, COMPANY_ID)).thenReturn(null);

		Object data =
				service(rateMapper, mock(TradeRateReplyMapper.class))
						.getRateList(COMPANY_ID, ITEM_ID, 1, 20, null, null, null, null);
		assertThat(data).isEqualTo(List.of());
	}

	@Test
	@DisplayName("汇总：总分、星级分布、绑定标签含 0 数量")
	void summaryAvgStarsAndBoundTags() {
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		stubItem(rateMapper);
		when(rateMapper.selectList(any()))
				.thenReturn(List.of(published(1L, 5, false), published(2L, 5, false), published(3L, 4, false)));

		TradeRateLexiconGoodsMapper goodsMapper = mock(TradeRateLexiconGoodsMapper.class);
		when(goodsMapper.selectList(any())).thenReturn(List.of(bind(9L), bind(8L)));
		TradeRateLexiconMapper lexiconMapper = mock(TradeRateLexiconMapper.class);
		when(lexiconMapper.selectList(any())).thenReturn(List.of(tag(9L, "音质很好"), tag(8L, "佩戴舒适")));
		TradeRateTagRelMapper tagRelMapper = mock(TradeRateTagRelMapper.class);
		when(tagRelMapper.selectList(any())).thenReturn(List.of(rel(1L, 9L), rel(2L, 9L)));

		@SuppressWarnings("unchecked")
		Map<String, Object> data =
				(Map<String, Object>)
						service(
										rateMapper,
										mock(TradeRateReplyMapper.class),
										goodsMapper,
										lexiconMapper,
										tagRelMapper)
								.getRateSummary(COMPANY_ID, ITEM_ID, null);

		assertThat(((Number) data.get("total_count")).intValue()).isEqualTo(3);
		assertThat(data.get("avg_star")).isEqualTo(4.7);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> stars = (List<Map<String, Object>>) data.get("stars");
		assertThat(stars).hasSize(5);
		assertThat(stars.get(0).get("star")).isEqualTo(5);
		assertThat(stars.get(0).get("count")).isEqualTo(2);
		assertThat(stars.get(0).get("percent")).isEqualTo(67);
		assertThat(stars.get(1).get("star")).isEqualTo(4);
		assertThat(stars.get(1).get("count")).isEqualTo(1);
		assertThat(stars.get(1).get("percent")).isEqualTo(33);

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> tags = (List<Map<String, Object>>) data.get("tags");
		assertThat(tags).hasSize(2);
		assertThat(tags.get(0).get("lexicon_id")).isEqualTo(9L);
		assertThat(tags.get(0).get("count")).isEqualTo(2);
		assertThat(tags.get(1).get("lexicon_id")).isEqualTo(8L);
		assertThat(tags.get(1).get("count")).isEqualTo(0);
	}

	@Test
	@DisplayName("商品不存在时汇总返回零值对象")
	void missingItemSummaryReturnsZeros() {
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		when(rateMapper.selectItemsRowMapByItemIdAndCompanyId(ITEM_ID, COMPANY_ID)).thenReturn(null);

		@SuppressWarnings("unchecked")
		Map<String, Object> data =
				(Map<String, Object>)
						service(rateMapper, mock(TradeRateReplyMapper.class))
								.getRateSummary(COMPANY_ID, ITEM_ID, null);

		assertThat(data.get("avg_star")).isEqualTo(0.0);
		assertThat(data.get("total_count")).isEqualTo(0);
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> stars = (List<Map<String, Object>>) data.get("stars");
		assertThat(stars).hasSize(5);
		assertThat(stars.get(0).get("count")).isEqualTo(0);
		assertThat(data.get("tags")).isEqualTo(List.of());
	}

	private static String lastCountSql(TradeRateMapper rateMapper) {
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Wrapper<TradeRate>> captor = ArgumentCaptor.forClass(Wrapper.class);
		org.mockito.Mockito.verify(rateMapper, org.mockito.Mockito.atLeastOnce()).selectCount(captor.capture());
		return captor.getValue().getSqlSegment();
	}

	private static void stubItem(TradeRateMapper rateMapper) {
		when(rateMapper.selectItemsRowMapByItemIdAndCompanyId(ITEM_ID, COMPANY_ID))
				.thenReturn(Map.of("goods_id", GOODS_ID));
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

	private static WxappTradeRateListService service(
			TradeRateMapper rateMapper, TradeRateReplyMapper replyMapper) {
		return service(
				rateMapper,
				replyMapper,
				mock(TradeRateLexiconGoodsMapper.class),
				mock(TradeRateLexiconMapper.class),
				mock(TradeRateTagRelMapper.class));
	}

	private static WxappTradeRateListService service(
			TradeRateMapper rateMapper,
			TradeRateReplyMapper replyMapper,
			TradeRateLexiconGoodsMapper goodsMapper,
			TradeRateLexiconMapper lexiconMapper,
			TradeRateTagRelMapper tagRelMapper) {
		MemberAccountService members = mock(MemberAccountService.class);
		StringRedisTemplate redis = mock(StringRedisTemplate.class);
		@SuppressWarnings("unchecked")
		HashOperations<String, Object, Object> hash = mock(HashOperations.class);
		when(redis.opsForHash()).thenReturn(hash);
		when(hash.get(any(), any())).thenReturn(null);
		return new WxappTradeRateListService(
				rateMapper, replyMapper, members, redis, goodsMapper, lexiconMapper, tagRelMapper);
	}

	private static TradeRate published(long rateId, int star, boolean top) {
		TradeRate rate = new TradeRate();
		rate.setRateId(rateId);
		rate.setCompanyId(COMPANY_ID);
		rate.setItemId(ITEM_ID);
		rate.setGoodsId(GOODS_ID);
		rate.setUserId(0L);
		rate.setStar(star);
		rate.setContent("ok");
		rate.setContentLen(2);
		rate.setRatePic(top ? "a.jpg" : "");
		rate.setRatePicNum(top ? 1 : 0);
		rate.setIsTop(top);
		rate.setDisabled(false);
		rate.setAnonymous(false);
		rate.setIsReply(false);
		rate.setCreated(100);
		rate.setReviewStatus(TradeRateReviewStatus.PUBLISHED);
		return rate;
	}

	private static TradeRateLexiconGoods bind(long lexiconId) {
		TradeRateLexiconGoods row = new TradeRateLexiconGoods();
		row.setCompanyId(COMPANY_ID);
		row.setLexiconId(lexiconId);
		row.setGoodsId(GOODS_ID);
		return row;
	}

	private static TradeRateLexicon tag(long lexiconId, String name) {
		TradeRateLexicon row = new TradeRateLexicon();
		row.setLexiconId(lexiconId);
		row.setCompanyId(COMPANY_ID);
		row.setWordType("TAG");
		row.setWordName(name);
		return row;
	}

	private static TradeRateTagRel rel(long rateId, long lexiconId) {
		TradeRateTagRel row = new TradeRateTagRel();
		row.setCompanyId(COMPANY_ID);
		row.setRateId(rateId);
		row.setLexiconId(lexiconId);
		return row;
	}
}
