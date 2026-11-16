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
 * ② 落支付节点：定金预售 deposit+tail 双行、全款 full 单行；uk_order_node 幂等。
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
	 * 落待付支付节点（幂等）。定金预售创建 deposit + tail；全款创建 full。
	 */
	@Transactional(rollbackFor = Exception.class)
	public void ensurePresalePaymentNodes(long companyId, long orderId, PresaleOrderContext ctx) {
		if ("full".equals(ctx.presaleType())) {
			insertNodeIfAbsent(companyId, orderId, "full");
			return;
		}
		insertNodeIfAbsent(companyId, orderId, "deposit");
		insertNodeIfAbsent(companyId, orderId, "tail");
	}

	/**
	 * @deprecated 使用 {@link #ensurePresalePaymentNodes}；保留兼容单测与旧调用方。
	 * @return 全款节点或定金节点（不含 tail）
	 */
	@Deprecated
	@Transactional(rollbackFor = Exception.class)
	public OrderPresalePaymentNode createNodeIfAbsent(long companyId, long orderId, PresaleOrderContext ctx) {
		ensurePresalePaymentNodes(companyId, orderId, ctx);
		String nodeType = "full".equals(ctx.presaleType()) ? "full" : "deposit";
		return nodeMapper.selectOne(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getOrderId, orderId)
				.eq(OrderPresalePaymentNode::getNodeType, nodeType));
	}

	private OrderPresalePaymentNode insertNodeIfAbsent(long companyId, long orderId, String nodeType) {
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
		node.setAmount(0);
		node.setPayStatus("NOTPAY");
		node.setCreated(now);
		node.setUpdated(now);
		nodeMapper.insert(node);
		return node;
	}
}
