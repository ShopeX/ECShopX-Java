package cn.shopex.ecshopx.orders.service.front.wxapp;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleSnapshotSupport;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleWxappPayFeeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.OptionalInt;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * {@code POST /order_new} 创单成功响应：补充支付展示字段（与 {@link WxappPaymentService} 应付口径一致）。
 */
@Service
public class WxappOrderNewCreateResponsePayFieldsEnricher {

	private final NormalOrdersMapper normalOrdersMapper;
	private final OrderPresalePaymentNodeMapper orderPresalePaymentNodeMapper;
	private final OrderPresaleWxappPayFeeService orderPresaleWxappPayFeeService;

	public WxappOrderNewCreateResponsePayFieldsEnricher(
			NormalOrdersMapper normalOrdersMapper,
			OrderPresalePaymentNodeMapper orderPresalePaymentNodeMapper,
			OrderPresaleWxappPayFeeService orderPresaleWxappPayFeeService) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.orderPresalePaymentNodeMapper = orderPresalePaymentNodeMapper;
		this.orderPresaleWxappPayFeeService = orderPresaleWxappPayFeeService;
	}

	public void enrich(long companyId, Map<String, Object> out) {
		long orderId = parseOrderId(out.get("order_id"));
		if (companyId <= 0L || orderId <= 0L) {
			putNonPresaleDefaults(out);
			return;
		}
		NormalOrders order =
				normalOrdersMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (order == null) {
			putNonPresaleDefaults(out);
			return;
		}

		boolean isPresale = OrderPresaleSnapshotSupport.isPresaleFlag(order.getIsPresale());
		out.put("is_presale", isPresale);
		putPayStatus(order, out);
		if (!isPresale) {
			out.put("pay_fee", resolveNonPresalePayFeeFen(order, out.get("total_fee")));
			return;
		}

		String presaleType = OrderPresaleSnapshotSupport.presaleType(order.getPresaleSnapshot());
		if (presaleType != null) {
			out.put("presale_type", presaleType);
		}
		OptionalInt payFee = orderPresaleWxappPayFeeService.peekPayFeeFen(companyId, order);
		out.put("pay_fee", payFee.isPresent() ? payFee.getAsInt() : 0);

		if ("deposit".equals(presaleType)) {
			putNodeAmount(companyId, orderId, "deposit", "presale_deposit_fee", out);
			putNodeAmount(companyId, orderId, "tail", "presale_tail_fee", out);
		}
	}

	private static void putPayStatus(NormalOrders order, Map<String, Object> out) {
		String payStatus = order.getPayStatus();
		if (StringUtils.hasText(payStatus)) {
			out.put("pay_status", payStatus.trim());
		}
	}

	private void putNodeAmount(
			long companyId, long orderId, String nodeType, String outKey, Map<String, Object> out) {
		OrderPresalePaymentNode node =
				orderPresalePaymentNodeMapper.selectOne(
						new LambdaQueryWrapper<OrderPresalePaymentNode>()
								.eq(OrderPresalePaymentNode::getCompanyId, companyId)
								.eq(OrderPresalePaymentNode::getOrderId, orderId)
								.eq(OrderPresalePaymentNode::getNodeType, nodeType)
								.last("LIMIT 1"));
		if (node != null && node.getAmount() != null && node.getAmount() > 0) {
			out.put(outKey, node.getAmount());
		}
	}

	private static void putNonPresaleDefaults(Map<String, Object> out) {
		out.put("is_presale", false);
		out.put("pay_fee", parseFeeToInt(out.get("total_fee")));
		if (!out.containsKey("pay_status")) {
			out.put("pay_status", "NOTPAY");
		}
	}

	private static int resolveNonPresalePayFeeFen(NormalOrders order, Object totalFeeFallback) {
		int cny = computeCnyFeeFromNormalOrder(order);
		if (cny > 0) {
			return cny;
		}
		return parseFeeToInt(totalFeeFallback);
	}

	private static int computeCnyFeeFromNormalOrder(NormalOrders order) {
		double feeRate = order.getFeeRate() == null ? 0.0 : order.getFeeRate().doubleValue();
		long totalFee = 0L;
		if (StringUtils.hasText(order.getTotalFee())) {
			try {
				totalFee = Long.parseLong(order.getTotalFee().trim());
			} catch (NumberFormatException ignored) {
				totalFee = 0L;
			}
		}
		BigDecimal fr = BigDecimal.valueOf(feeRate).setScale(4, RoundingMode.HALF_UP);
		return fr.multiply(BigDecimal.valueOf(totalFee)).setScale(0, RoundingMode.HALF_UP).intValue();
	}

	private static long parseOrderId(Object raw) {
		if (raw == null) {
			return 0L;
		}
		if (raw instanceof Number n) {
			return n.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(raw).trim());
		} catch (NumberFormatException e) {
			return 0L;
		}
	}

	private static int parseFeeToInt(Object raw) {
		if (raw == null) {
			return 0;
		}
		if (raw instanceof Number n) {
			return n.intValue();
		}
		try {
			return Integer.parseInt(String.valueOf(raw).trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}