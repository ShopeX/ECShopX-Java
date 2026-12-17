package cn.shopex.ecshopx.orders.service.normal.create;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.PresaleOrderContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 预售下单后挂载节点应付与抵扣（ECX-10824 / F-206）。
 *
 * <p>在 {@link OrderPresaleNodePaymentService#applyPayable} 前须已由
 * {@link NormalOrderPresaleEnrichmentService#ensurePresalePaymentNodes} 创建双节点。
 */
@Service
public class OrderPresaleCreatePaymentMountService {

	private final OrderPresaleNodePaymentService nodePaymentService;
	private final OrderPresalePaymentStateService paymentStateService;
	private final ObjectMapper objectMapper;

	public OrderPresaleCreatePaymentMountService(
			OrderPresaleNodePaymentService nodePaymentService,
			OrderPresalePaymentStateService paymentStateService,
			ObjectMapper objectMapper) {
		this.nodePaymentService = nodePaymentService;
		this.paymentStateService = paymentStateService;
		this.objectMapper = objectMapper;
	}

	@Transactional(rollbackFor = Exception.class)
	public void applyFromCreatedOrder(NormalOrderCreateParams p, PresaleOrderContext ctx, long orderId) {
		Map<String, Object> od = p.getOrderData();
		if (od == null || od.isEmpty()) {
			return;
		}
		int itemFee = intVal(od.get("item_fee"), ctx.itemTotalFee());
		int marketingDiscount = resolveMarketingDiscount(od);
		SnapshotPayableRule rule = readPayableRule(ctx.snapshotJson());

		int[] payable = PresaleNodeMath.splitPayable(
				ctx.presaleType(), itemFee, marketingDiscount,
				rule.depositMode, rule.depositRatio, rule.depositAmount);

		int freight = intVal(od.get("freight_fee"), 0);
		String deliveryType = deliveryTypeOf(str(od.get("receipt_type")));

		nodePaymentService.applyPayable(
				ctx.companyId(), orderId, ctx.presaleType(),
				payable[0], payable[1], payable[2], freight, deliveryType);

		// ECX-11760：point_use=积分数、point_fee=抵扣金额（分）分别按 D:A 分摊；退款用个数
		int pointFee = intVal(od.get("point_fee"), 0);
		int pointUse = intVal(od.get("point_use"), 0);
		if (pointUse <= 0) {
			pointUse = intVal(od.get("point"), 0);
		}
		if (pointFee > 0 || pointUse > 0) {
			int[] feeSplit = PresaleNodeMath.splitPoints(payable[0], pointFee, payable[1]);
			int[] useSplit = PresaleNodeMath.splitPoints(payable[0], pointUse, payable[1]);
			nodePaymentService.applyDeductions(
					ctx.companyId(),
					orderId,
					ctx.presaleType(),
					payable[1],
					payable[2],
					useSplit[0],
					feeSplit[0],
					useSplit[1],
					feeSplit[1],
					0,
					0);
		}
		if ("deposit".equals(ctx.presaleType())) {
			paymentStateService.completeZeroCashNodeIfNeeded(ctx.companyId(), orderId, "deposit");
		} else if ("full".equals(ctx.presaleType())) {
			paymentStateService.completeZeroCashNodeIfNeeded(ctx.companyId(), orderId, "full");
		}
	}

	/**
	 * 营销优惠（分）：券/满减/满折计入；会员折扣排除。
	 *
	 * <p>{@code discount_fee} 为结算汇总（通常已含券与活动），有值时用「汇总 − 会员」避免与
	 * {@code coupon_discount} 二次相加；仅 coupon 有值（create 路径偶发 discount_fee=0）时兜底用券额。
	 */
	static int resolveMarketingDiscount(Map<String, Object> od) {
		int coupon = intVal(od.get("coupon_discount"), 0);
		int member = intVal(od.get("member_discount"), 0);
		int discount = intVal(od.get("discount_fee"), 0);
		if (discount > 0) {
			return Math.max(0, discount - member);
		}
		return Math.max(0, coupon);
	}

	private SnapshotPayableRule readPayableRule(String snapshotJson) {
		SnapshotPayableRule rule = new SnapshotPayableRule();
		if (!StringUtils.hasText(snapshotJson)) {
			return rule;
		}
		try {
			JsonNode root = objectMapper.readTree(snapshotJson.trim());
			JsonNode mode = root.get("deposit_mode");
			if (mode != null && mode.isTextual()) {
				rule.depositMode = mode.asText();
			}
			JsonNode ratio = root.get("deposit_ratio");
			if (ratio != null && ratio.isNumber()) {
				rule.depositRatio = ratio.asInt();
			}
			JsonNode amount = root.get("deposit_amount");
			if (amount != null && amount.isNumber()) {
				rule.depositAmount = amount.asInt();
			}
		} catch (Exception ignored) {
			// 缺字段时 splitPayable 走 ratio 默认
		}
		return rule;
	}

	private static String deliveryTypeOf(String receiptType) {
		return "ziti".equals(receiptType)
				? PresaleFreightPolicy.DELIVERY_ZITI
				: PresaleFreightPolicy.DELIVERY_EXPRESS;
	}

	private static String str(Object o) {
		return o == null ? "" : String.valueOf(o).trim();
	}

	private static int intVal(Object o, int def) {
		if (o == null) {
			return def;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(o).trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static final class SnapshotPayableRule {
		String depositMode;
		Integer depositRatio;
		Integer depositAmount;
	}
}
