package cn.shopex.ecshopx.orders.service.presale;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.util.StringUtils;

/** 解析订单 {@code presale_snapshot}（列表/状态文案共用，只读）。 */
public final class OrderPresaleSnapshotSupport {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private OrderPresaleSnapshotSupport() {}

	public static String presaleType(String presaleSnapshotJson) {
		JsonNode root = readRoot(presaleSnapshotJson);
		if (root == null) {
			return null;
		}
		JsonNode type = root.get("presale_type");
		if (type == null || type.isNull() || !StringUtils.hasText(type.asText())) {
			return null;
		}
		String t = type.asText().trim();
		return "full".equals(t) || "deposit".equals(t) ? t : null;
	}

	public static boolean depositPaidStatus(Object payStatus) {
		String status = payStatus == null ? "" : String.valueOf(payStatus);
		return "ADVANCE_PAY".equals(status) || "TAIL_PAY".equals(status);
	}

	public static Integer tailStartEpoch(String presaleSnapshotJson) {
		return intField(readRoot(presaleSnapshotJson), "tail_start");
	}

	public static Integer tailEndEpoch(String presaleSnapshotJson) {
		return intField(readRoot(presaleSnapshotJson), "tail_end");
	}

	public static Integer depositStartEpoch(String presaleSnapshotJson) {
		return intField(readRoot(presaleSnapshotJson), "deposit_start");
	}

	public static Integer depositEndEpoch(String presaleSnapshotJson) {
		return intField(readRoot(presaleSnapshotJson), "deposit_end");
	}

	public static String shipRule(String presaleSnapshotJson) {
		JsonNode root = readRoot(presaleSnapshotJson);
		if (root == null) {
			return null;
		}
		JsonNode n = root.get("ship_rule");
		if (n == null || n.isNull() || !StringUtils.hasText(n.asText())) {
			return null;
		}
		String rule = n.asText().trim();
		return "specified_date".equals(rule) || "tail_days".equals(rule) ? rule : null;
	}

	public static Integer shipDateEpoch(String presaleSnapshotJson) {
		return intField(readRoot(presaleSnapshotJson), "ship_date");
	}

	public static Integer shipDays(String presaleSnapshotJson) {
		return intField(readRoot(presaleSnapshotJson), "ship_days");
	}

	public static boolean depositRefundable(String presaleSnapshotJson) {
		JsonNode root = readRoot(presaleSnapshotJson);
		return root != null && root.path("deposit_refundable").asBoolean(false);
	}

	public static void putListPresaleFields(Map<String, Object> target, boolean isPresale, String presaleSnapshotJson) {
		target.put("is_presale", isPresale);
		if (!isPresale) {
			return;
		}
		String type = presaleType(presaleSnapshotJson);
		if (type != null) {
			target.put("presale_type", type);
		}
		Integer tailStart = tailStartEpoch(presaleSnapshotJson);
		if (tailStart != null) {
			target.put("presale_tail_start", tailStart);
		}
		Integer tailEnd = tailEndEpoch(presaleSnapshotJson);
		if (tailEnd != null) {
			target.put("presale_tail_end", tailEnd);
		}
		// C/后管文案用：是否可退定金（只读快照；取消按钮仍只信 can_apply_cancel）
		target.put("deposit_refundable", depositRefundable(presaleSnapshotJson));
	}

	public static boolean isPresaleFlag(Object raw) {
		if (raw instanceof Boolean b) {
			return b;
		}
		if (raw instanceof Number n) {
			return n.intValue() != 0;
		}
		if (raw == null) {
			return false;
		}
		String t = String.valueOf(raw).trim();
		return "1".equals(t) || "true".equalsIgnoreCase(t);
	}

	private static JsonNode readRoot(String json) {
		if (!StringUtils.hasText(json)) {
			return null;
		}
		try {
			return MAPPER.readTree(json.trim());
		} catch (Exception e) {
			return null;
		}
	}

	private static Integer intField(JsonNode root, String field) {
		if (root == null) {
			return null;
		}
		JsonNode n = root.get(field);
		if (n == null || n.isNull() || !n.isNumber()) {
			return null;
		}
		return n.asInt();
	}
}
