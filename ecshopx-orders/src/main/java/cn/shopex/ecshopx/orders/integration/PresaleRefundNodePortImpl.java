package cn.shopex.ecshopx.orders.integration;

import cn.shopex.ecshopx.common.port.order.PresaleRefundNodePort;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.Arrays;
import org.springframework.stereotype.Service;

@Service
public class PresaleRefundNodePortImpl implements PresaleRefundNodePort {

	private final OrderPresalePaymentNodeMapper nodeMapper;

	public PresaleRefundNodePortImpl(OrderPresalePaymentNodeMapper nodeMapper) {
		this.nodeMapper = nodeMapper;
	}

	@Override
	public void markRefunded(long companyId, long orderId, String presaleNodeTypes) {
		if (presaleNodeTypes == null || presaleNodeTypes.isBlank()) {
			return;
		}
		Arrays.stream(presaleNodeTypes.split(","))
				.map(String::trim)
				.filter(type -> !type.isEmpty())
				.forEach(type -> nodeMapper.update(
						null,
						new LambdaUpdateWrapper<OrderPresalePaymentNode>()
								.eq(OrderPresalePaymentNode::getCompanyId, companyId)
								.eq(OrderPresalePaymentNode::getOrderId, orderId)
								.eq(OrderPresalePaymentNode::getNodeType, type)
								.eq(OrderPresalePaymentNode::getPayStatus, "PAYED")
								.set(OrderPresalePaymentNode::getPayStatus, "REFUNDED")
								.set(OrderPresalePaymentNode::getUpdated, (int) (System.currentTimeMillis() / 1000L))));
	}
}
