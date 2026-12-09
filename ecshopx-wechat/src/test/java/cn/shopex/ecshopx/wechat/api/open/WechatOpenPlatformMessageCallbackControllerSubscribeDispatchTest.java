package cn.shopex.ecshopx.wechat.api.open;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.WechatSubscribeDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WxShopsAddDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WxShopsUpdateDispatchPublisher;
import cn.shopex.ecshopx.wechat.domain.WechatAuth;
import cn.shopex.ecshopx.wechat.mapper.WechatAuthMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

@ExtendWith(MockitoExtension.class)
class WechatOpenPlatformMessageCallbackControllerSubscribeDispatchTest {

	private static final String TOKEN = "verify-tok";
	private static final int SKEW = 300;

	@Mock
	private WechatSubscribeDispatchPublisher publisher;

	@Mock
	private WxShopsAddDispatchPublisher wxShopsAddDispatchPublisher;

	@Mock
	private WxShopsUpdateDispatchPublisher wxShopsUpdateDispatchPublisher;

	@Mock
	private WechatAuthMapper wechatAuthMapper;

	@Mock
	private WechatOpenPlatformCallbackReplayGuard replayGuard;

	private WechatOpenPlatformMessageCallbackController controller;
	private final AtomicInteger nonceSeq = new AtomicInteger();

	@BeforeEach
	void setUp() {
		controller =
				new WechatOpenPlatformMessageCallbackController(
						publisher,
						wxShopsAddDispatchPublisher,
						wxShopsUpdateDispatchPublisher,
						wechatAuthMapper,
						replayGuard,
						TOKEN,
						SKEW);
		WechatAuth auth = new WechatAuth();
		auth.setCompanyId(42L);
		when(wechatAuthMapper.selectById("wxAuthorizer1")).thenReturn(auth);
		lenient()
				.when(replayGuard.assertFreshAndOnce(anyString(), anyString(), anyString(), anyInt(), anyInt()))
				.thenReturn(true);
	}

	@Test
	void whenEventIsSubscribe_thenPublishPayloadContainsOpenIdCompanyAndEvent() throws Exception {
		String xml =
				"<xml><MsgType><![CDATA[event]]></MsgType><Event><![CDATA[subscribe]]></Event>"
						+ "<FromUserName><![CDATA[open-id-1]]></FromUserName></xml>";

		ResponseEntity<String> res = postSigned(xml);

		assertEquals(HttpStatus.OK, res.getStatusCode());
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> cap = ArgumentCaptor.forClass((Class) Map.class);
		verify(publisher).publish(cap.capture());
		verify(wxShopsAddDispatchPublisher, never()).publish(any());
		verify(wxShopsUpdateDispatchPublisher, never()).publish(any());
		Map<String, Object> m = cap.getValue();
		assertEquals("open-id-1", m.get("openId"));
		assertEquals("wxAuthorizer1", m.get("authorizerAppId"));
		assertEquals(42L, m.get("company_id"));
		assertEquals("subscribe", m.get("event"));
	}

	@Test
	void whenEventIsUnsubscribe_thenPublishWithUnsubscribeEvent() throws Exception {
		String xml =
				"<xml><MsgType><![CDATA[event]]></MsgType><Event><![CDATA[unsubscribe]]></Event>"
						+ "<FromUserName><![CDATA[open-id-2]]></FromUserName></xml>";

		ResponseEntity<String> res = postSigned(xml);

		assertEquals(HttpStatus.OK, res.getStatusCode());
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> cap = ArgumentCaptor.forClass((Class) Map.class);
		verify(publisher).publish(cap.capture());
		verify(wxShopsAddDispatchPublisher, never()).publish(any());
		verify(wxShopsUpdateDispatchPublisher, never()).publish(any());
		Map<String, Object> m = cap.getValue();
		assertEquals("unsubscribe", m.get("event"));
		assertEquals("open-id-2", m.get("openId"));
	}

	@Test
	void whenCallbackTokenSet_andPostSignatureValid_thenPublishes() throws NoSuchAlgorithmException {
		String xml =
				"<xml><MsgType><![CDATA[event]]></MsgType><Event><![CDATA[subscribe]]></Event>"
						+ "<FromUserName><![CDATA[open-id-x]]></FromUserName></xml>";

		ResponseEntity<String> res = postSigned(xml);

		assertEquals(HttpStatus.OK, res.getStatusCode());
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> cap = ArgumentCaptor.forClass((Class) Map.class);
		verify(publisher).publish(cap.capture());
		verify(wxShopsAddDispatchPublisher, never()).publish(any());
		verify(wxShopsUpdateDispatchPublisher, never()).publish(any());
		assertEquals("open-id-x", cap.getValue().get("openId"));
	}

	@Test
	void whenCallbackTokenSet_andPostSignatureValid_thenPublishesUnsubscribeEvent()
			throws NoSuchAlgorithmException {
		String xml =
				"<xml><MsgType><![CDATA[event]]></MsgType><Event><![CDATA[unsubscribe]]></Event>"
						+ "<FromUserName><![CDATA[open-id-u]]></FromUserName></xml>";

		ResponseEntity<String> res = postSigned(xml);

		assertEquals(HttpStatus.OK, res.getStatusCode());
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> cap = ArgumentCaptor.forClass((Class) Map.class);
		verify(publisher).publish(cap.capture());
		verify(wxShopsAddDispatchPublisher, never()).publish(any());
		verify(wxShopsUpdateDispatchPublisher, never()).publish(any());
		Map<String, Object> m = cap.getValue();
		assertEquals("unsubscribe", m.get("event"));
		assertEquals("open-id-u", m.get("openId"));
	}

	@Test
	void whenCallbackTokenSet_andPostSignatureInvalid_thenForbiddenAndNoPublish() throws Exception {
		String ts = String.valueOf(System.currentTimeMillis() / 1000L);
		String nonce = "nonce-a";
		String xml =
				"<xml><MsgType><![CDATA[event]]></MsgType><Event><![CDATA[subscribe]]></Event>"
						+ "<FromUserName><![CDATA[open-id-x]]></FromUserName></xml>";

		ResponseEntity<String> res =
				controller.handleMessage(
						"wxAuthorizer1", "not-a-valid-sig", null, ts, nonce, xml, new MockHttpServletRequest());

		assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
		verify(publisher, never()).publish(any());
		verify(wxShopsAddDispatchPublisher, never()).publish(any());
		verify(wxShopsUpdateDispatchPublisher, never()).publish(any());
	}

	private ResponseEntity<String> postSigned(String xml) throws NoSuchAlgorithmException {
		String ts = String.valueOf(System.currentTimeMillis() / 1000L);
		String nonce = "nonce-" + nonceSeq.incrementAndGet();
		String sig = sha1HexSorted(TOKEN, ts, nonce);
		return controller.handleMessage(
				"wxAuthorizer1", sig, null, ts, nonce, xml, new MockHttpServletRequest());
	}

	private static String sha1HexSorted(String token, String timestamp, String nonce)
			throws NoSuchAlgorithmException {
		String[] arr = new String[] {token, timestamp, nonce};
		Arrays.sort(arr);
		String plain = arr[0] + arr[1] + arr[2];
		MessageDigest md = MessageDigest.getInstance("SHA-1");
		byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
		StringBuilder sb = new StringBuilder(digest.length * 2);
		for (byte b : digest) {
			sb.append(String.format("%02x", b));
		}
		return sb.toString();
	}
}
