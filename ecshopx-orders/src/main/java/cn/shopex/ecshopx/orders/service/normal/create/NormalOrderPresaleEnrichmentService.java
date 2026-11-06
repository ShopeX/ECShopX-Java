package cn.shopex.ecshopx.orders.service.normal.create;

import cn.shopex.ecshopx.common.order.normal.PresaleOrderContext;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 预售订单富化与节点落库（ECX-10797 / F-103，方案 A 挂载）。
 *
 * <p>下单编排通过 {@code OrderCreatePresalePort}（goods 实现）取得 {@link PresaleOrderContext} 后，
 * 由本服务：① 回填订单列 is_presale / presale_snapshot / tail_pay_deadline（orderData 键）；
 * ② 落支付节点（deposit/full 待付），节点以 uk_order_node 幂等（重复请求返回原节点，不重复建）。
 */
@Service
public class NormalOrderPresaleEnrichmentService {

	private final OrderPresalePaymentNodeMapper nodeMapper;

	public NormalOrderPresaleEnrichmentService(OrderPresalePaymentNodeMapper nodeMapper) {
		this.nodeMapper = nodeMapper;
	}

	/** 回填订单数据键（编排层 orderData 透传 NormalOrders 持久化）。 */
	public void enrichOrderData(Map<String, Object> orderData, PresaleOrderContext ctx) {
		orderData.put("is_presale", true);
		orderData.put("presale_snapshot", ctx.snapshotJson());
		orderData.put("tail_pay_deadline", ctx.tailPayDeadline());
	}

	/**
	 * 落待付支付节点（幂等：同订单同节点类型已存在时直接返回原节点）。
	 *
	 * @return 节点记录（已存在则为原记录）
	 */
	@Transactional(rollbackFor = Exception.class)
	public OrderPresalePaymentNode createNodeIfAbsent(long companyId, long orderId, PresaleOrderContext ctx) {
		String nodeType = "full".equals(ctx.presaleType()) ? "full" : "deposit";
		OrderPresalePaymentNode existing = nodeMapper.selectOne(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getOrderId, orderId)
				.eq(OrderPresalePaymentNode::getNodeType, nodeType));
		if (existing != null) {
			return existing;
		}
		int now = (int) Instant.now().getEpochSecond();
		OrderPresalePaymentNode node = new OrderPresalePaymentNode();
		node.setCompanyId(companyId);
		node.setOrderId(orderId);
		node.setNodeType(nodeType);
		node.setAmount("full".equals(ctx.presaleType()) ? ctx.totalFee() : ctx.depositAmount());
		node.setPayStatus("NOTPAY");
		node.setCreated(now);
		node.setUpdated(now);
		nodeMapper.insert(node);
		return node;
	}
}
