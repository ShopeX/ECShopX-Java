package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleTailTimeoutService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.OptionalInt;
import org.springframework.stereotype.Service;

/**
 * C 端发起支付：预售单 {@code pay_fee} = 当前节点 {@link OrderPresalePaymentStateService#cashPayable}（ECX-10800）。
 */
@Service
public class OrderPresaleWxappPayFeeService {

	private final OrderPresalePaymentNodeMapper nodeMapper;
	private final OrderPresalePaymentStateService paymentStateService;
	private final OrderPresaleTailTimeoutService tailTimeoutService;

	public OrderPresaleWxappPayFeeService(
			OrderPresalePaymentNodeMapper nodeMapper,
			OrderPresalePaymentStateService paymentStateService,
			OrderPresaleTailTimeoutService tailTimeoutService) {
		this.nodeMapper = nodeMapper;
		this.paymentStateService = paymentStateService;
		this.tailTimeoutService = tailTimeoutService;
	}

	/** 非预售返回 empty；无可付节点返回 empty。 */
	public OptionalInt peekPayFeeFen(long companyId, NormalOrders order) {
		if (order == null || !OrderPresaleSnapshotSupport.isPresaleFlag(order.getIsPresale())) {
			return OptionalInt.empty();
		}
		OrderPresalePaymentNode node = openPayableNode(companyId, order, false);
		if (node == null) {
			return OptionalInt.empty();
		}
		return OptionalInt.of(paymentStateService.cashPayable(node));
	}

	/** 发起支付：尾款窗内对 ADVANCE_PAY 调用 {@code enterTailWindow}，与回调 TAIL_PAY 分支对齐。 */
	public int requirePayFeeFen(long companyId, NormalOrders order) {
		if (order == null || !OrderPresaleSnapshotSupport.isPresaleFlag(order.getIsPresale())) {
			throw new BadRequestException("当前订单不需要支付");
		}
		assertOrderOpenForPayment(order);
		OrderPresalePaymentNode node = openPayableNode(companyId, order, true);
		if (node == null) {
			throw new BadRequestException("当前订单不需要支付");
		}
		int cash = paymentStateService.cashPayable(node);
		if (cash < 0) {
			throw new BadRequestException("当前订单不需要支付");
		}
		return cash;
	}

	private OrderPresalePaymentNode openPayableNode(long companyId, NormalOrders order, boolean forPayment) {
		String nodeType = OrderPresalePayableNodeResolver.resolveFromOrder(order);
		if (nodeType == null) {
			return null;
		}
		if ("tail".equals(nodeType)) {
			if (forPayment) {
				assertTailPaymentAllowed(companyId, order);
			} else if (!inTailWindowNow(order)) {
				// 定金已付、未到尾款窗：当前无可付现金，避免创单/首页把尾款金额当成 pay_fee
				return null;
			}
		}
		OrderPresalePaymentNode node = nodeMapper.selectOne(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getCompanyId, companyId)
				.eq(OrderPresalePaymentNode::getOrderId, order.getOrderId())
				.eq(OrderPresalePaymentNode::getNodeType, nodeType)
				.last("LIMIT 1"));
		if (node == null || !"NOTPAY".equals(node.getPayStatus())) {
			return null;
		}
		return node;
	}

	private static void assertOrderOpenForPayment(NormalOrders order) {
		String orderStatus = order.getOrderStatus() == null ? "" : order.getOrderStatus().trim();
		if ("CANCEL".equals(orderStatus)) {
			throw new BadRequestException("订单已取消");
		}
		String payStatus = order.getPayStatus() == null ? "" : order.getPayStatus().trim();
		if ("CLOSED".equals(payStatus)) {
			throw new BadRequestException("订单已关闭");
		}
	}

	private void assertTailPaymentAllowed(long companyId, NormalOrders order) {
		if (!inTailWindowNow(order)) {
			throw new BadRequestException("未到尾款支付时间");
		}
		String payStatus = order.getPayStatus() == null ? "" : order.getPayStatus().trim();
		if ("ADVANCE_PAY".equals(payStatus)) {
			paymentStateService.enterTailWindow(companyId, order.getOrderId());
		}
	}

	private boolean inTailWindowNow(NormalOrders order) {
		int now = (int) (System.currentTimeMillis() / 1000L);
		return tailTimeoutService.inTailWindow(order.getPresaleSnapshot(), now);
	}
}