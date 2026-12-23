package cn.shopex.ecshopx.orders.service.checkout;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.util.StringUtils;

/** 从结账快照 {@code order_data} 判断预售首期是否为定金（建单后不确认券/积分/配额）。 */
public final class OrderCheckoutSnapshotPresaleSupport {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private OrderCheckoutSnapshotPresaleSupport() {}

	/**
	 * 预售且本次支付仅为定金：持久化正式单后保持占用，不 {@code confirmAfterOrder}。
	 * 全款预售或尾款付清场景不在此跳过确认。
	 */
	public static boolean shouldDeferAssetConfirmAfterMaterialize(String orderDataJson) {
		JsonNode root = readRoot(orderDataJson);
		if (root == null || !isPresale(root)) {
			return false;
		}
		String payStage = text(root.get("presale_pay_stage"));
		if (StringUtils.hasText(payStage)) {
			return "deposit".equals(payStage);
		}
		return "deposit".equals(text(root.get("presale_type")));
	}

	private static boolean isPresale(JsonNode root) {
		JsonNode flag = root.get("is_presale");
		if (flag == null || flag.isNull()) {
			return false;
		}
		if (flag.isBoolean()) {
			return flag.booleanValue();
		}
		if (flag.isNumber()) {
			return flag.intValue() != 0;
		}
		String s = flag.asText("").trim();
		return "1".equals(s) || "true".equalsIgnoreCase(s);
	}

	private static JsonNode readRoot(String raw) {
		if (raw == null || raw.isBlank()) {
			return null;
		}
		try {
			return MAPPER.readTree(raw);
		} catch (Exception e) {
			return null;
		}
	}

	private static String text(JsonNode node) {
		if (node == null || node.isNull() || !StringUtils.hasText(node.asText())) {
			return "";
		}
		return node.asText().trim();
	}

	/** 正式单尚未落库时，从支付请求里的 {@code checkout_order_data} 推断预售节点类型。 */
	public static String resolveTradeNodeTypeFromCheckoutData(java.util.Map<String, Object> paymentData) {
		if (paymentData == null) {
			return null;
		}
		Object raw = paymentData.get("checkout_order_data");
		String json = null;
		if (raw instanceof String s) {
			json = s;
		} else if (raw instanceof java.util.Map<?, ?>) {
			try {
				json = MAPPER.writeValueAsString(raw);
			} catch (Exception e) {
				return null;
			}
		}
		return resolveTradeNodeTypeFromOrderDataJson(json);
	}

	/** 从结账快照已保存的 {@code order_data_json} 推断预售节点类型。 */
	public static String resolveTradeNodeTypeFromOrderDataJson(String orderDataJson) {
		JsonNode root = readRoot(orderDataJson);
		if (root == null || !isPresale(root)) {
			return null;
		}
		String payStage = text(root.get("presale_pay_stage"));
		if ("deposit".equals(payStage)) {
			return "deposit";
		}
		if ("full".equals(payStage) || "tail".equals(payStage)) {
			return payStage;
		}
		String presaleType = text(root.get("presale_type"));
		if ("deposit".equals(presaleType) || "full".equals(presaleType)) {
			return presaleType;
		}
		return null;
	}
}