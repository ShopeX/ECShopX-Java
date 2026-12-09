package cn.shopex.ecshopx.wechat.api.open;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

@ExtendWith(MockitoExtension.class)
class WechatOpenPlatformMessageCallbackControllerSecurityTest {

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

	@BeforeEach
	void setUpAuth() {
		WechatAuth auth = new WechatAuth();
		auth.setCompanyId(42L);
		lenient().when(wechatAuthMapper.selectById("wxAuthorizer1")).thenReturn(auth);
	}

	@Test
	void post_whenTokenEmpty_returnsForbiddenAndDoesNotPublish() {
		WechatOpenPlatformMessageCallbackController c = controller("");
		String xml = subscribeXml("open-id-x");

		ResponseEntity<String> res =
				c.handleMessage("wxAuthorizer1", "any", null, "1", "n", xml, new MockHttpServletRequest());

		assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
		verify(publisher, never()).publish(any());
		verify(replayGuard, never()).assertFreshAndOnce(anyString(), anyString(), anyString(), anyInt(), anyInt());
	}

	@Test
	void get_whenTokenEmpty_returnsForbidden() {
		WechatOpenPlatformMessageCallbackController c = controller("");

		ResponseEntity<String> res = c.verifyCallbackUrl("wxAuthorizer1", "sig", "1", "n", "echo");

		assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
	}

	@Test
	void post_whenSignatureInvalid_returnsForbiddenAndDoesNotPublish() throws Exception {
		WechatOpenPlatformMessageCallbackController c = controller(TOKEN);
		String ts = String.valueOf(System.currentTimeMillis() / 1000L);
		String xml = subscribeXml("open-id-x");

		ResponseEntity<String> res =
				c.handleMessage(
						"wxAuthorizer1", "not-a-valid-sig", null, ts, "nonce-a", xml, new MockHttpServletRequest());

		assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
		verify(publisher, never()).publish(any());
		verify(replayGuard, never()).assertFreshAndOnce(anyString(), anyString(), anyString(), anyInt(), anyInt());
	}

	@Test
	void post_whenTimestampExpired_returnsForbiddenAndDoesNotPublish() throws Exception {
		WechatOpenPlatformMessageCallbackController c = controller(TOKEN);
		String ts = String.valueOf(System.currentTimeMillis() / 1000L - 400);
		String nonce = "nonce-exp";
		String sig = sha1HexSorted(TOKEN, ts, nonce);
		when(replayGuard.assertFreshAndOnce(eq(nonce), eq(ts), eq(sig), eq(SKEW), eq(SKEW * 2)))
				.thenReturn(false);
		String xml = subscribeXml("open-id-x");

		ResponseEntity<String> res =
				c.handleMessage("wxAuthorizer1", sig, null, ts, nonce, xml, new MockHttpServletRequest());

		assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
		verify(publisher, never()).publish(any());
	}

	@Test
	void post_whenNonceReplayed_returnsForbiddenAndDoesNotPublish() throws Exception {
		WechatOpenPlatformMessageCallbackController c = controller(TOKEN);
		String ts = String.valueOf(System.currentTimeMillis() / 1000L);
		String nonce = "nonce-dup";
		String sig = sha1HexSorted(TOKEN, ts, nonce);
		when(replayGuard.assertFreshAndOnce(eq(nonce), eq(ts), eq(sig), eq(SKEW), eq(SKEW * 2)))
				.thenReturn(false);
		String xml = subscribeXml("open-id-x");

		ResponseEntity<String> res =
				c.handleMessage("wxAuthorizer1", sig, null, ts, nonce, xml, new MockHttpServletRequest());

		assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
		verify(publisher, never()).publish(any());
	}

	@Test
	void post_whenSignatureAndReplayOk_publishes() throws Exception {
		WechatOpenPlatformMessageCallbackController c = controller(TOKEN);
		String ts = String.valueOf(System.currentTimeMillis() / 1000L);
		String nonce = "nonce-ok";
		String sig = sha1HexSorted(TOKEN, ts, nonce);
		when(replayGuard.assertFreshAndOnce(eq(nonce), eq(ts), eq(sig), eq(SKEW), eq(SKEW * 2)))
				.thenReturn(true);
		String xml = subscribeXml("open-id-ok");

		ResponseEntity<String> res =
				c.handleMessage("wxAuthorizer1", sig, null, ts, nonce, xml, new MockHttpServletRequest());

		assertEquals(HttpStatus.OK, res.getStatusCode());
		verify(publisher).publish(any());
	}

	@Test
	void get_whenSignatureAndReplayOk_echoes() throws Exception {
		WechatOpenPlatformMessageCallbackController c = controller(TOKEN);
		String ts = String.valueOf(System.currentTimeMillis() / 1000L);
		String nonce = "nonce-get";
		String echo = "echo-str";
		String sig = sha1HexSortedFour(TOKEN, ts, nonce, echo);
		when(replayGuard.assertFreshAndOnce(eq(nonce), eq(ts), eq(sig), eq(SKEW), eq(SKEW * 2)))
				.thenReturn(true);

		ResponseEntity<String> res = c.verifyCallbackUrl("wxAuthorizer1", sig, ts, nonce, echo);

		assertEquals(HttpStatus.OK, res.getStatusCode());
		assertEquals(echo, res.getBody());
	}

	private WechatOpenPlatformMessageCallbackController controller(String token) {
		return new WechatOpenPlatformMessageCallbackController(
				publisher,
				wxShopsAddDispatchPublisher,
				wxShopsUpdateDispatchPublisher,
				wechatAuthMapper,
				replayGuard,
				token,
				SKEW);
	}

	private static String subscribeXml(String openId) {
		return "<xml><MsgType><![CDATA[event]]></MsgType><Event><![CDATA[subscribe]]></Event>"
				+ "<FromUserName><![CDATA["
				+ openId
				+ "]]></FromUserName></xml>";
	}

	private static String sha1HexSorted(String token, String timestamp, String nonce)
			throws NoSuchAlgorithmException {
		String[] arr = new String[] {token, timestamp, nonce};
		Arrays.sort(arr);
		return sha1Hex(arr[0] + arr[1] + arr[2]);
	}

	private static String sha1HexSortedFour(String token, String timestamp, String nonce, String echo)
			throws NoSuchAlgorithmException {
		String[] arr = new String[] {token, timestamp, nonce, echo};
		Arrays.sort(arr);
		return sha1Hex(arr[0] + arr[1] + arr[2] + arr[3]);
	}

	private static String sha1Hex(String plain) throws NoSuchAlgorithmException {
		MessageDigest md = MessageDigest.getInstance("SHA-1");
		byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
		StringBuilder sb = new StringBuilder(digest.length * 2);
		for (byte b : digest) {
			sb.append(String.format("%02x", b));
		}
		return sb.toString();
	}
}
