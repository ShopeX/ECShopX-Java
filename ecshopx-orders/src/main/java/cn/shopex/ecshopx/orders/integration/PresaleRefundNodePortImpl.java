package cn.shopex.ecshopx.orders.integration;

import cn.shopex.ecshopx.common.port.order.PresaleRefundNodePort;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.mapper.CancelOrdersMapper;
import cn.shopex.ecshopx.orders.domain.CancelOrders;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleDepositRefundEligibility;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Arrays;
import org.springframework.stereotype.Service;

@Service
public class PresaleRefundNodePortImpl implements PresaleRefundNodePort {

	private final OrderPresalePaymentNodeMapper nodeMapper;
	private final CancelOrdersMapper cancelOrdersMapper;

	public PresaleRefundNodePortImpl(
			OrderPresalePaymentNodeMapper nodeMapper, CancelOrdersMapper cancelOrdersMapper) {
		this.nodeMapper = nodeMapper;
		this.cancelOrdersMapper = cancelOrdersMapper;
	}

	@Override
	public void markRefunded(long companyId, long orderId, String presaleNodeTypes) {
		if (presaleNodeTypes == null || presaleNodeTypes.isBlank()) {
			return;
		}
		int now = (int) (System.currentTimeMillis() / 1000L);
		Arrays.stream(presaleNodeTypes.split(","))
				.map(String::trim)
				.filter(type -> !type.isEmpty())
				.forEach(
						type ->
								nodeMapper.update(
										null,
										new LambdaUpdateWrapper<OrderPresalePaymentNode>()
												.eq(OrderPresalePaymentNode::getCompanyId, companyId)
												.eq(OrderPresalePaymentNode::getOrderId, orderId)
												.eq(OrderPresalePaymentNode::getNodeType, type)
												.eq(OrderPresalePaymentNode::getPayStatus, "PAYED")
												.set(OrderPresalePaymentNode::getPayStatus, "REFUNDED")
												.set(
														OrderPresalePaymentNode::getRefundStatus,
														OrderPresaleDepositRefundEligibility.REFUND_SUCCESS)
												.set(OrderPresalePaymentNode::getUpdated, now)));
	}

	@Override
	public void markCancelRefunded(long companyId, long orderId) {
		cancelOrdersMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<CancelOrders>()
				.eq(CancelOrders::getCompanyId, companyId)
				.eq(CancelOrders::getOrderId, orderId)
				.eq(CancelOrders::getRefundStatus, "PROCESSING")
				.set(CancelOrders::getRefundStatus, "SUCCESS"));
	}
}
