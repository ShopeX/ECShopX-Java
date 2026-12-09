package cn.shopex.ecshopx.dispatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;

class DispatchPayloadRedactorTest {

	@Test
	void redact_masksPasswordKeys_keepsOthers() {
		Map<String, Object> out =
				DispatchPayloadRedactor.redact(Map.of("company_id", 1L, "password", "Secret1!", "token", "abc"));
		assertEquals(1L, out.get("company_id"));
		assertEquals("***", out.get("password"));
		assertEquals("abc", out.get("token"));
	}
}
