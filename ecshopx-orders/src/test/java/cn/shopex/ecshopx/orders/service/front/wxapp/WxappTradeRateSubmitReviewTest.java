package cn.shopex.ecshopx.orders.service.front.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.TradeRate;
import cn.shopex.ecshopx.orders.domain.TradeRateLexicon;
import cn.shopex.ecshopx.orders.domain.TradeRateLexiconType;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewSetting;
import cn.shopex.ecshopx.orders.domain.TradeRateReviewStatus;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateLexiconMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateMapper;
import cn.shopex.ecshopx.orders.mapper.TradeRateReviewSettingMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@DisplayName("C 端提交/重提跑审核规则（ECX-11826）")
class WxappTradeRateSubmitReviewTest {

	private static final long COMPANY_ID = 1L;
	private static final long USER_ID = 200L;
	private static final long ORDER_ID = 300L;
	private static final long ITEM_ID = 400L;
	private static final long RATE_ID = 100L;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(cfg, "");
		TableInfoHelper.initTableInfo(assistant, TradeRate.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateReviewSetting.class);
		TableInfoHelper.initTableInfo(assistant, TradeRateLexicon.class);
		TableInfoHelper.initTableInfo(assistant, NormalOrdersItems.class);
	}

	@Test
	void addRate_starOutOfRangeRejected() {
		NormalOrdersMapper orderMapper = mock(NormalOrdersMapper.class);
		WxappTradeRateAddRateService service =
				new WxappTradeRateAddRateService(orderMapper, mock(WxappTradeRateAddRateTxService.class));
		Map<String, Object> merged = new LinkedHashMap<>();
		merged.put("order_id", ORDER_ID);
		merged.put(
				"rates",
				List.of(Map.of("item_id", ITEM_ID, "content", "好评", "star", 6)));
		assertThatThrownBy(() -> service.addRate(merged, Map.of("company_id", COMPANY_ID, "user_id", USER_ID)))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("star 无效");
		verify(orderMapper, never()).selectOne(any());
	}

	@Test
	void addRate_forbiddenRejectsWholeOrderWithoutInsert() {
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		NormalOrdersItemsMapper itemMapper = mock(NormalOrdersItemsMapper.class);
		NormalOrdersMapper orderMapper = mock(NormalOrdersMapper.class);
		WxappTradeRateAddRateTxService tx =
				new WxappTradeRateAddRateTxService(
						rateMapper, itemMapper, orderMapper, judge(globalOff(), List.of(forbidden("坏词"))), mock(TradeRateTagApplyService.class));
		NormalOrders order = new NormalOrders();
		order.setOrderClass("normal");
		assertThatThrownBy(
						() ->
								tx.addRate(
										order,
										ORDER_ID,
										COMPANY_ID,
										USER_ID,
										null,
										false,
										List.of(
												new WxappTradeRateAddRateTxService.RateLine(ITEM_ID, "正常", 5, List.of()),
												new WxappTradeRateAddRateTxService.RateLine(
														ITEM_ID + 1, "含坏词", 5, List.of()))))
				.isInstanceOf(cn.shopex.ecshopx.common.exception.ResourceException.class)
				.hasMessage("评价包含禁用词，无法提交");
		verify(rateMapper, never()).insert(any(TradeRate.class));
	}

	@Test
	void addRate_globalOffNoHit_publishes() {
		TradeRateMapper rateMapper = mock(TradeRateMapper.class);
		when(rateMapper.selectCount(any())).thenReturn(0L);
		when(rateMapper.selectItemsRowMapByItemIdAndCompanyId(ITEM_ID, COMPANY_ID))
				.thenReturn(Map.of("goods_id", 88L));
		when(rateMapper.insert(any(TradeRate.class)))
				.thenAnswer(
						inv -> {
							TradeRate entity = inv.getArgument(0);
							entity.setRateId(RATE_ID);
							return 1;
						});
		NormalOrdersItemsMapper itemMapper = mock(NormalOrdersItemsMapper.class);
		when(itemMapper.selectOne(any())).thenReturn(null);
		when(itemMapper.update(any(), any())).thenReturn(1);
		NormalOrdersMapper orderMapper = mock(NormalOrdersMapper.class);
		when(orderMapper.updateById(any(NormalOrders.class))).thenReturn(1);
		TradeRateTagApplyService tags = mock(TradeRateTagApplyService.class);
		WxappTradeRateAddRateTxService tx =
				new WxappTradeRateAddRateTxService(
						rateMapper, itemMapper, orderMapper, judge(globalOff(), List.of()), tags);
		NormalOrders order = new NormalOrders();
		order.setOrderClass("normal");

		Object result =
				tx.addRate(
						order,
						ORDER_ID,
						COMPANY_ID,
						USER_ID,
						null,
						false,
						List.of(new WxappTradeRateAddRateTxService.RateLine(ITEM_ID, "好评", 5, List.of(""))));

		ArgumentCaptor<TradeRate> captor = ArgumentCaptor.forClass(TradeRate.class);
		verify(rateMapper).insert(captor.capture());
		assertThat(captor.getValue().getReviewStatus()).isEqualTo(TradeRateReviewStatus.PUBLISHED);
		assertThat(captor.getValue().getRatePicNum()).isEqualTo(0);
		verify(tags).apply(COMPANY_ID, RATE_ID, 88L, "好评");
		assertThat(result).isInstanceOf(List.class);
	}

	@Test
	void resubmit_globalOffNoHit_publishes() {
		TradeRate rate = rejected();
		TradeRateMapper mapper = mock(TradeRateMapper.class);
		when(mapper.selectOne(any())).thenReturn(rate);
		when(mapper.update(any(), any())).thenReturn(1);
		TradeRateTagApplyService tags = mock(TradeRateTagApplyService.class);
		WxappTradeRateResubmitService service =
				new WxappTradeRateResubmitService(mapper, judge(globalOff(), List.of()), tags);

		Map<String, Object> row =
				service.resubmit(
						COMPANY_ID, USER_ID, Map.of("rate_id", RATE_ID, "content", "改后好评", "star", 5));

		assertThat(row.get("review_status")).isEqualTo(TradeRateReviewStatus.PUBLISHED);
		verify(tags).apply(COMPANY_ID, RATE_ID, 88L, "改后好评");
	}

	@Test
	void resubmit_forbiddenDoesNotUpdate() {
		TradeRate rate = rejected();
		TradeRateMapper mapper = mock(TradeRateMapper.class);
		when(mapper.selectOne(any())).thenReturn(rate);
		WxappTradeRateResubmitService service =
				new WxappTradeRateResubmitService(
						mapper, judge(globalOff(), List.of(forbidden("坏词"))), mock(TradeRateTagApplyService.class));

		assertThatThrownBy(
						() ->
								service.resubmit(
										COMPANY_ID, USER_ID, Map.of("rate_id", RATE_ID, "content", "又有坏词")))
				.isInstanceOf(cn.shopex.ecshopx.common.exception.ResourceException.class)
				.hasMessage("评价包含禁用词，无法提交");
		verify(mapper, never()).update(any(), any());
	}

	@Test
	void resubmit_starOutOfRangeRejected() {
		TradeRateMapper mapper = mock(TradeRateMapper.class);
		when(mapper.selectOne(any())).thenReturn(rejected());
		WxappTradeRateResubmitService service =
				new WxappTradeRateResubmitService(
						mapper, judge(null, List.of()), mock(TradeRateTagApplyService.class));
		assertThatThrownBy(
						() ->
								service.resubmit(
										COMPANY_ID,
										USER_ID,
										Map.of("rate_id", RATE_ID, "content", "改", "star", 0)))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("star 无效");
	}

	private static TradeRate rejected() {
		TradeRate rate = new TradeRate();
		rate.setRateId(RATE_ID);
		rate.setCompanyId(COMPANY_ID);
		rate.setUserId(USER_ID);
		rate.setGoodsId(88L);
		rate.setDisabled(false);
		rate.setReviewStatus(TradeRateReviewStatus.REJECTED);
		rate.setResubmitCount(0);
		rate.setStar(5);
		rate.setRatePicNum(0);
		rate.setRatePic("");
		return rate;
	}

	private static TradeRateReviewJudge judge(TradeRateReviewSetting setting, List<TradeRateLexicon> words) {
		TradeRateReviewSettingMapper settingMapper = mock(TradeRateReviewSettingMapper.class);
		when(settingMapper.selectById(anyLong())).thenReturn(setting);
		TradeRateLexiconMapper lexiconMapper = mock(TradeRateLexiconMapper.class);
		when(lexiconMapper.selectList(any())).thenReturn(words);
		return new TradeRateReviewJudge(settingMapper, lexiconMapper);
	}

	private static TradeRateReviewSetting globalOff() {
		TradeRateReviewSetting row = new TradeRateReviewSetting();
		row.setCompanyId(COMPANY_ID);
		row.setGlobalReviewEnabled(false);
		row.setRejectEnabled(true);
		row.setSensitiveEnabled(true);
		row.setLowStarEnabled(true);
		row.setLowStarThreshold(2);
		row.setImageEnabled(true);
		return row;
	}

	private static TradeRateLexicon forbidden(String name) {
		TradeRateLexicon row = new TradeRateLexicon();
		row.setCompanyId(COMPANY_ID);
		row.setWordType(TradeRateLexiconType.FORBIDDEN);
		row.setWordName(name);
		return row;
	}
}
