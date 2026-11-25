package cn.shopex.ecshopx.orders.service.normal.create;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.common.order.normal.OrderCreatePresaleCartPort;
import cn.shopex.ecshopx.common.order.normal.PresaleCheckoutPayableRule;
import cn.shopex.ecshopx.common.order.normal.PresaleCheckoutPayableRulePort;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * 预售结算预览金额（ECX-10824 补充 / F-206）：{@code getOrderTempInfo}、{@code getFreightFee}
 * 与下单节点拆分口径一致，不写库。
 */
@Service
public class OrderPresaleCheckoutPreviewEnrichmentService {

	private final OrderCreatePresaleCartPort presaleCartPort;
	private final PresaleCheckoutPayableRulePort payableRulePort;

	public OrderPresaleCheckoutPreviewEnrichmentService(
			OrderCreatePresaleCartPort presaleCartPort, PresaleCheckoutPayableRulePort payableRulePort) {
		this.presaleCartPort = presaleCartPort;
		this.payableRulePort = payableRulePort;
	}

	/** 向 {@code orderData} 写入预售展示字段（分）。非预售 no-op。 */
	public void enrich(NormalOrderCreateParams state) {
		if (state == null || !presaleCartPort.isPresaleCart(state)) {
			return;
		}
		Map<String, Object> od = state.getOrderData();
		if (od == null) {
			return;
		}
		long companyId = longVal(state.getParams().get("company_id"));
		Long goodsId = firstGoodsId(od);
		if (goodsId == null) {
			return;
		}
		Optional<PresaleCheckoutPayableRule> ruleOpt = payableRulePort.findRule(companyId, goodsId);
		if (ruleOpt.isEmpty()) {
			return;
		}
		PresaleCheckoutPayableRule rule = ruleOpt.get();
		String presaleType = rule.presaleType();
		int itemFee = intVal(od.get("item_fee"), 0);
		int marketingDiscount = OrderPresaleCreatePaymentMountService.resolveMarketingDiscount(od);
		int[] payable = PresaleNodeMath.splitPayable(
				presaleType, itemFee, marketingDiscount,
				rule.depositMode(), rule.depositRatio(), rule.depositAmount());

		int a = payable[0];
		int d = payable[1];
		int t = payable[2];
		int pointFee = intVal(od.get("point_fee"), 0);
		int depositBalanceUse = intVal(od.get("deposit_fee"), 0);

		od.put("is_presale", true);
		od.put("presale_type", presaleType);
		od.put("presale_item_payable", a);
		od.put("presale_deposit_fee", d);
		od.put("presale_tail_fee", t);

		int freight = intVal(od.get("freight_fee"), 0);
		String receipt = str(od.get("receipt_type"));
		String deliveryType =
				"ziti".equals(receipt) ? PresaleFreightPolicy.DELIVERY_ZITI : PresaleFreightPolicy.DELIVERY_EXPRESS;
		int[] nodeFreight = PresaleFreightPolicy.nodeFreight(presaleType, deliveryType, freight);

		// 现金应付始终回写（含 0）：避免全额积分时前端误用金额字段当待付
		if ("deposit".equals(presaleType)) {
			int[] points = PresaleNodeMath.splitPoints(a, pointFee, d);
			int pDeposit = points[0];
			int pTail = points[1];
			int depositAmount = d + nodeFreight[0];
			int tailAmount = t + nodeFreight[1];
			int balanceOnDeposit = PresaleNodeMath.clampBalance(depositAmount, pDeposit, depositBalanceUse);
			int depositCash = Math.max(0, depositAmount - pDeposit - balanceOnDeposit);
			int tailCash = Math.max(0, tailAmount - pTail);
			od.put("presale_payable_fee", depositCash);
			od.put("presale_tail_payable_fee", tailCash);
		} else {
			int fullAmount = a + nodeFreight[0];
			int[] points = PresaleNodeMath.splitPoints(a, pointFee, 0);
			int balance = PresaleNodeMath.clampBalance(fullAmount, points[1], depositBalanceUse);
			od.put("presale_payable_fee", Math.max(0, fullAmount - points[1] - balance));
		}
	}

	private static Long firstGoodsId(Map<String, Object> od) {
		Object items = od.get("items");
		if (!(items instanceof List<?> list)) {
			return null;
		}
		for (Object el : list) {
			if (!(el instanceof Map<?, ?> raw)) {
				continue;
			}
			@SuppressWarnings("unchecked")
			Map<String, Object> line = (Map<String, Object>) raw;
			long gid = longVal(line.get("goods_id"));
			if (gid > 0) {
				return gid;
			}
		}
		return null;
	}

	private static String str(Object v) {
		return v == null ? "" : v.toString().trim();
	}

	private static long longVal(Object v) {
		if (v instanceof Number n) {
			return n.longValue();
		}
		if (v == null) {
			return 0L;
		}
		try {
			return Long.parseLong(v.toString().trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int intVal(Object v, int def) {
		if (v == null) {
			return def;
		}
		if (v instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(v.toString().trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}
}