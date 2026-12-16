package cn.shopex.ecshopx.members.service.h5.register;

import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MemberRegistrationAttributionExtrasTest {

	@Test
	void from_putsBothKeysWhenPresent() {
		Map<String, Object> src = new LinkedHashMap<>();
		src.put("distributor_id", 269);
		src.put("salesperson_id", 12L);
		src.put("other", "x");
		Map<String, Object> out = MemberRegistrationAttributionExtras.from(src);
		assertEquals(269, out.get("distributor_id"));
		assertEquals(12L, out.get("salesperson_id"));
		assertFalse(out.containsKey("other"));
	}

	@Test
	void from_omitsNullValuesAndMissingKeys() {
		Map<String, Object> src = new LinkedHashMap<>();
		src.put("distributor_id", null);
		src.put("username", "13800138000");
		Map<String, Object> out = MemberRegistrationAttributionExtras.from(src);
		assertTrue(out.isEmpty());
	}

	@Test
	void from_nullSource_returnsEmpty() {
		assertTrue(MemberRegistrationAttributionExtras.from(null).isEmpty());
	}
}