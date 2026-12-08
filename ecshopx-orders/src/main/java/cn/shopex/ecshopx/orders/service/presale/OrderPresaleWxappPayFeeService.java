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
		return requirePayFeeFen(
				companyId,
				order,
				order != null && OrderPresaleSnapshotSupport.isPresaleFlag(order.getIsPresale()));
	}

	/** @param presaleOrder 调用方已确认为预售（含 order_info 兜底）时为 true */
	public int requirePayFeeFen(long companyId, NormalOrders order, boolean presaleOrder) {
		if (order == null || !presaleOrder) {
			throw new BadRequestException("当前订单不需要支付");
		}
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
		if ("tail".equals(nodeType) && forPayment) {
			assertTailPaymentAllowed(companyId, order);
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

	private void assertTailPaymentAllowed(long companyId, NormalOrders order) {
		int now = (int) (System.currentTimeMillis() / 1000L);
		if (!tailTimeoutService.inTailWindow(order.getPresaleSnapshot(), now)) {
			throw new BadRequestException("未到尾款支付时间");
		}
		String payStatus = order.getPayStatus() == null ? "" : order.getPayStatus().trim();
		if ("ADVANCE_PAY".equals(payStatus)) {
			paymentStateService.enterTailWindow(companyId, order.getOrderId());
		}
	}
}