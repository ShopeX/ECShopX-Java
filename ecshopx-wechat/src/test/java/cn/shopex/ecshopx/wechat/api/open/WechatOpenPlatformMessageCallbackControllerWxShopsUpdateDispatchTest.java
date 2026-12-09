package cn.shopex.ecshopx.wechat.api.open;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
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
class WechatOpenPlatformMessageCallbackControllerWxShopsUpdateDispatchTest {

	private static final String TOKEN = "verify-tok";
	private static final int SKEW = 300;

	@Mock
	private WechatSubscribeDispatchPublisher wechatSubscribeDispatchPublisher;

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
						wechatSubscribeDispatchPublisher,
						wxShopsAddDispatchPublisher,
						wxShopsUpdateDispatchPublisher,
						wechatAuthMapper,
						replayGuard,
						TOKEN,
						SKEW);
		WechatAuth auth = new WechatAuth();
		auth.setCompanyId(99L);
		when(wechatAuthMapper.selectById("wxAid")).thenReturn(auth);
		when(replayGuard.assertFreshAndOnce(anyString(), anyString(), anyString(), anyInt(), anyInt()))
				.thenReturn(true);
	}

	@Test
	void whenEventIsModifyStoreAuditInfo_thenPublishPayloadContainsAuditFields() throws Exception {
		String xml =
				"<xml><MsgType><![CDATA[event]]></MsgType>"
						+ "<Event><![CDATA[modify_store_audit_info]]></Event>"
						+ "<audit_id><![CDATA[audit-up-1]]></audit_id>"
						+ "<status><![CDATA[4]]></status>"
						+ "<reason><![CDATA[audit done]]></reason></xml>";

		ResponseEntity<String> res = postSigned(xml);

		assertEquals(HttpStatus.OK, res.getStatusCode());
		@SuppressWarnings("unchecked")
		ArgumentCaptor<Map<String, Object>> cap = ArgumentCaptor.forClass((Class) Map.class);
		verify(wxShopsUpdateDispatchPublisher).publish(cap.capture());
		verify(wxShopsAddDispatchPublisher, never()).publish(any());
		verify(wechatSubscribeDispatchPublisher, never()).publish(any());
		Map<String, Object> m = cap.getValue();
		assertEquals("audit-up-1", m.get("audit_id"));
		assertEquals("4", m.get("status"));
		assertEquals("audit done", m.get("reason"));
	}

	@Test
	void whenEventIsModifyStoreAuditInfo_thenAddPublisherNeverCalled() throws Exception {
		String xml =
				"<xml><MsgType><![CDATA[event]]></MsgType>"
						+ "<Event><![CDATA[modify_store_audit_info]]></Event>"
						+ "<audit_id><![CDATA[a]]></audit_id>"
						+ "<status><![CDATA[1]]></status>"
						+ "<reason><![CDATA[r]]></reason></xml>";

		postSigned(xml);

		verify(wxShopsAddDispatchPublisher, never()).publish(any());
	}

	@Test
	void whenEventIsAddStoreAuditInfo_thenUpdatePublisherNeverCalled() throws Exception {
		String xml =
				"<xml><MsgType><![CDATA[event]]></MsgType>"
						+ "<Event><![CDATA[add_store_audit_info]]></Event>"
						+ "<audit_id><![CDATA[audit-42]]></audit_id>"
						+ "<status><![CDATA[2]]></status>"
						+ "<reason><![CDATA[review note]]></reason>"
						+ "<is_upgrade><![CDATA[0]]></is_upgrade>"
						+ "<poiid><![CDATA[poi-x]]></poiid></xml>";

		postSigned(xml);

		verify(wxShopsUpdateDispatchPublisher, never()).publish(any());
		verify(wxShopsAddDispatchPublisher).publish(any());
	}

	private ResponseEntity<String> postSigned(String xml) throws NoSuchAlgorithmException {
		String ts = String.valueOf(System.currentTimeMillis() / 1000L);
		String nonce = "nonce-" + nonceSeq.incrementAndGet();
		String sig = sha1HexSorted(TOKEN, ts, nonce);
		return controller.handleMessage("wxAid", sig, null, ts, nonce, xml, new MockHttpServletRequest());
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
