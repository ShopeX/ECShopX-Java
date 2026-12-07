package cn.shopex.ecshopx.members.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.goods.PresaleStartNoticeScheduleReadPort;
import cn.shopex.ecshopx.common.goods.PresaleSubscribeGoodsPort;
import cn.shopex.ecshopx.common.goods.PresaleSubscribeWxaDetailLink;
import cn.shopex.ecshopx.common.port.members.PresaleStartNoticeWxaSubscribeSendPort;
import cn.shopex.ecshopx.members.domain.SubscribeNotice;
import cn.shopex.ecshopx.wechat.repository.WeappAuthorizerAppidRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

@ExtendWith(MockitoExtension.class)
class PresaleStartNoticeWxaTemplateOrchestratorTest {

	@Mock private PresaleStartNoticeMatchService matchService;
	@Mock private PresaleStartNoticeScheduleReadPort scheduleReadPort;
	@Mock private PresaleSubscribeGoodsPort presaleSubscribeGoodsPort;
	@Mock private PresaleStartNoticeWxaSubscribeSendPort sendPort;
	@Mock private WeappAuthorizerAppidRepository weappAuthorizerAppidRepository;
	@Mock private StringRedisTemplate sharedStringRedisTemplate;
	@Mock private HashOperations<String, Object, Object> hashOperations;
	@Mock private ObjectMapper objectMapper;

	@InjectMocks private PresaleStartNoticeWxaTemplateOrchestrator orchestrator;

	@Test
	void formatSaleStartTime_formatsShanghaiWallClock() {
		assertThat(PresaleStartNoticeWxaTemplateOrchestrator.formatSaleStartTime(1_796_266_200L))
				.matches(".*\\d{4}年\\d{2}月\\d{2}日 \\d{2}:\\d{2}");
	}

	@Test
	@DisplayName("goodsId<=0 skips")
	void skipsWhenInvalidGoods() {
		orchestrator.dispatchIfApplicable(1L, 0L, 1_700_000_000L);
		verifyNoInteractions(matchService, sendPort);
	}

	@Test
	@DisplayName("stale target_epoch skips send")
	void skipsWhenStaleTarget() {
		when(scheduleReadPort.resolveScheduledSaleStartEpoch(1L, 88L)).thenReturn(OptionalInt.of(2_000));
		orchestrator.dispatchIfApplicable(1L, 88L, 1_000);
		verifyNoInteractions(matchService, sendPort);
	}

	@Test
	@DisplayName("disabled presale skips send")
	void skipsWhenPresaleOff() {
		when(scheduleReadPort.resolveScheduledSaleStartEpoch(1L, 88L)).thenReturn(OptionalInt.empty());
		orchestrator.dispatchIfApplicable(1L, 88L, 1_000);
		verifyNoInteractions(matchService, sendPort);
	}

	@Test
	@DisplayName("sends presaleStartNotice for pending wechat subscribers")
	void sendsForPending() {
		SubscribeNotice row = new SubscribeNotice();
		row.setOpenId("oid");
		row.setUserId(9L);
		long saleStart = 1_765_000_000L;
		when(scheduleReadPort.resolveScheduledSaleStartEpoch(1L, 88L)).thenReturn(OptionalInt.of((int) saleStart));
		when(matchService.listPending(1L, 88L, "wechat")).thenReturn(List.of(row));
		when(weappAuthorizerAppidRepository.findAuthorizerAppid(1L, "yykweishop"))
				.thenReturn(Optional.of("wxapp"));
		when(presaleSubscribeGoodsPort.resolveGoodsName(1L, 88L, "zh-CN")).thenReturn("预售商品");
		when(presaleSubscribeGoodsPort.resolveWxaDetailLink(1L, 88L))
				.thenReturn(new PresaleSubscribeWxaDetailLink(10685L, 0L));
		when(sharedStringRedisTemplate.opsForHash()).thenReturn(hashOperations);
		when(hashOperations.get(any(), eq("9"))).thenReturn(null);
		when(sendPort.send(any(), eq(true))).thenReturn(true);

		orchestrator.dispatchIfApplicable(1L, 88L, saleStart);

		verify(sendPort)
				.send(
						argThat(
								m -> {
									if (!"presaleStartNotice".equals(m.get("scenes_name"))) {
										return false;
									}
									if (!"wxapp".equals(m.get("appid")) || !"oid".equals(m.get("openid"))) {
										return false;
									}
									if (!"id=10685&dtid=0".equals(m.get("page_query_str"))) {
										return false;
									}
									@SuppressWarnings("unchecked")
									Map<String, Object> data = (Map<String, Object>) m.get("data");
									return data != null
											&& data.containsKey("sale_start_time")
											&& String.valueOf(data.get("sale_start_time")).contains("年");
								}),
						eq(true));
		verify(matchService).markSuccess(1L, 88L);
	}
}
