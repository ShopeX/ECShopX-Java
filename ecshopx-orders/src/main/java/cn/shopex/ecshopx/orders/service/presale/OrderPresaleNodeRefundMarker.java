package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Component;

/** 预售支付节点退款态写回（方案 B）：PROCESSING / SUCCESS。 */
@Component
public class OrderPresaleNodeRefundMarker {

	private final OrderPresalePaymentNodeMapper nodeMapper;

	public OrderPresaleNodeRefundMarker(OrderPresalePaymentNodeMapper nodeMapper) {
		this.nodeMapper = nodeMapper;
	}

	/** 建定金退款单后：{@code refund_status=PROCESSING}。 */
	public void markDepositProcessing(long companyId, long orderId) {
		if (companyId <= 0 || orderId <= 0) {
			return;
		}
		int now = (int) (System.currentTimeMillis() / 1000L);
		nodeMapper.update(
				null,
				new LambdaUpdateWrapper<OrderPresalePaymentNode>()
						.eq(OrderPresalePaymentNode::getCompanyId, companyId)
						.eq(OrderPresalePaymentNode::getOrderId, orderId)
						.eq(OrderPresalePaymentNode::getNodeType, "deposit")
						.eq(OrderPresalePaymentNode::getPayStatus, "PAYED")
						.set(
								OrderPresalePaymentNode::getRefundStatus,
								OrderPresaleDepositRefundEligibility.REFUND_PROCESSING)
						.set(OrderPresalePaymentNode::getUpdated, now));
	}

	/** 渠道退款成功：{@code refund_status=SUCCESS}（可与 pay_status=REFUNDED 同事务）。 */
	public void markNodesSuccess(long companyId, long orderId, String... nodeTypes) {
		if (companyId <= 0 || orderId <= 0 || nodeTypes == null) {
			return;
		}
		int now = (int) (System.currentTimeMillis() / 1000L);
		for (String type : nodeTypes) {
			if (type == null || type.isBlank()) {
				continue;
			}
			nodeMapper.update(
					null,
					new LambdaUpdateWrapper<OrderPresalePaymentNode>()
							.eq(OrderPresalePaymentNode::getCompanyId, companyId)
							.eq(OrderPresalePaymentNode::getOrderId, orderId)
							.eq(OrderPresalePaymentNode::getNodeType, type.trim())
							.set(
									OrderPresalePaymentNode::getRefundStatus,
									OrderPresaleDepositRefundEligibility.REFUND_SUCCESS)
							.set(OrderPresalePaymentNode::getUpdated, now));
		}
	}
}
