package cn.shopex.ecshopx.members.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.goods.PresaleSubscribeGoodsPort;
import cn.shopex.ecshopx.common.port.members.PresaleStartNoticeWxaSubscribeSendPort;
import cn.shopex.ecshopx.members.domain.SubscribeNotice;
import cn.shopex.ecshopx.wechat.repository.WeappAuthorizerAppidRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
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
	@Mock private PresaleSubscribeGoodsPort presaleSubscribeGoodsPort;
	@Mock private PresaleStartNoticeWxaSubscribeSendPort sendPort;
	@Mock private WeappAuthorizerAppidRepository weappAuthorizerAppidRepository;
	@Mock private StringRedisTemplate sharedStringRedisTemplate;
	@Mock private HashOperations<String, Object, Object> hashOperations;
	@Mock private ObjectMapper objectMapper;

	@InjectMocks private PresaleStartNoticeWxaTemplateOrchestrator orchestrator;

	@Test
	@DisplayName("goodsId<=0 skips")
	void skipsWhenInvalidGoods() {
		orchestrator.dispatchIfApplicable(1L, 0L);
		verifyNoInteractions(matchService, sendPort);
	}

	@Test
	@DisplayName("sends presaleStartNotice for pending wechat subscribers")
	void sendsForPending() {
		SubscribeNotice row = new SubscribeNotice();
		row.setOpenId("oid");
		row.setUserId(9L);
		when(matchService.listPending(1L, 88L, "wechat")).thenReturn(List.of(row));
		when(weappAuthorizerAppidRepository.findAuthorizerAppid(1L, "yykweishop"))
				.thenReturn(Optional.of("wxapp"));
		when(presaleSubscribeGoodsPort.resolveGoodsName(1L, 88L, "zh-CN")).thenReturn("预售商品");
		when(sharedStringRedisTemplate.opsForHash()).thenReturn(hashOperations);
		when(hashOperations.get(any(), eq("9"))).thenReturn(null);

		orchestrator.dispatchIfApplicable(1L, 88L);

		verify(sendPort)
				.send(
						argThat(
								m -> "presaleStartNotice".equals(m.get("scenes_name"))
										&& "wxapp".equals(m.get("appid"))
										&& "oid".equals(m.get("openid"))
										&& "goods_id=88".equals(m.get("page_query_str"))),
						eq(true));
		verify(matchService).markSuccess(1L, 88L);
	}
}
