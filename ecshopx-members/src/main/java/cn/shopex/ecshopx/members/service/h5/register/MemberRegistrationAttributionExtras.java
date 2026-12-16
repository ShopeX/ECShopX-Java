package cn.shopex.ecshopx.members.service.h5.register;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MemberRegistrationAttributionExtras {

	private static final String DISTRIBUTOR_ID = "distributor_id";
	private static final String SALESPERSON_ID = "salesperson_id";

	private MemberRegistrationAttributionExtras() {}

	public static Map<String, Object> from(Map<String, Object> source) {
		if (source == null || source.isEmpty()) {
			return new LinkedHashMap<>();
		}
		Map<String, Object> out = new LinkedHashMap<>();
		putIfPresent(out, source, DISTRIBUTOR_ID);
		putIfPresent(out, source, SALESPERSON_ID);
		return out;
	}

	private static void putIfPresent(Map<String, Object> out, Map<String, Object> source, String key) {
		if (!source.containsKey(key)) {
			return;
		}
		Object v = source.get(key);
		if (v != null) {
			out.put(key, v);
		}
	}
}