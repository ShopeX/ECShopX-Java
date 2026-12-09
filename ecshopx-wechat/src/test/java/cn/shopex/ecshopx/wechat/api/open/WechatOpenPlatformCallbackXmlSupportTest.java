package cn.shopex.ecshopx.wechat.api.open;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class WechatOpenPlatformCallbackXmlSupportTest {

	@Test
	void tryParsePlaintextEventXml_parsesLegitimateSubscribeEvent() {
		String xml =
				"<xml><MsgType><![CDATA[event]]></MsgType>"
						+ "<Event><![CDATA[subscribe]]></Event>"
						+ "<FromUserName><![CDATA[oUpF8uMuAJO_M2pxb1Q9zNjWeS6o]]></FromUserName></xml>";
		Optional<WechatOpenPlatformCallbackXmlSupport.ParsedEventXml> parsed =
				WechatOpenPlatformCallbackXmlSupport.tryParsePlaintextEventXml(xml);
		assertTrue(parsed.isPresent());
		assertEquals("event", parsed.get().msgType());
		assertEquals("subscribe", parsed.get().event());
		assertEquals("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o", parsed.get().fromUserName());
	}

	@Test
	void tryParsePlaintextEventXml_rejectsDoctype() {
		String xml =
				"<!DOCTYPE foo [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]>"
						+ "<xml><MsgType><![CDATA[event]]></MsgType>"
						+ "<Event><![CDATA[subscribe]]></Event>"
						+ "<FromUserName>&xxe;</FromUserName></xml>";
		assertTrue(WechatOpenPlatformCallbackXmlSupport.tryParsePlaintextEventXml(xml).isEmpty());
	}

	@Test
	void tryParsePlaintextEventXml_rejectsExternalEntityFileProbe() {
		String xml =
				"<!DOCTYPE foo [<!ENTITY xxe SYSTEM \"file:///etc/hosts\">]>"
						+ "<xml><MsgType>event</MsgType><Event>subscribe</Event>"
						+ "<FromUserName>&xxe;</FromUserName></xml>";
		assertTrue(WechatOpenPlatformCallbackXmlSupport.tryParsePlaintextEventXml(xml).isEmpty());
	}

	@Test
	void tryParsePlaintextEventXml_rejectsExternalDtdIntranetProbe() {
		String xml =
				"<!DOCTYPE foo SYSTEM \"http://127.0.0.1:9/xxe.dtd\">"
						+ "<xml><MsgType>event</MsgType><Event>subscribe</Event>"
						+ "<FromUserName>oOpenId</FromUserName></xml>";
		assertTrue(WechatOpenPlatformCallbackXmlSupport.tryParsePlaintextEventXml(xml).isEmpty());
	}
}
