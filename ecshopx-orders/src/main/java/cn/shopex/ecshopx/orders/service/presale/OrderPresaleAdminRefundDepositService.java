package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.exception.ForbiddenException;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 后管补退定金（免审）：建 ONLY_REFUND 并自动审过，写节点 {@code refund_status=PROCESSING}。
 */
@Service
public class OrderPresaleAdminRefundDepositService {

	private final NormalOrdersMapper normalOrdersMapper;
	private final OrderPresalePaymentNodeMapper nodeMapper;
	private final OrdersPresaleRefundExecutor refundExecutor;
	private final SupplierOrderMapper supplierOrderMapper;

	public OrderPresaleAdminRefundDepositService(
			NormalOrdersMapper normalOrdersMapper,
			OrderPresalePaymentNodeMapper nodeMapper,
			OrdersPresaleRefundExecutor refundExecutor,
			SupplierOrderMapper supplierOrderMapper) {
		this.normalOrdersMapper = normalOrdersMapper;
		this.nodeMapper = nodeMapper;
		this.refundExecutor = refundExecutor;
		this.supplierOrderMapper = supplierOrderMapper;
	}

	@Transactional(rollbackFor = Exception.class)
	public Map<String, Object> refundDeposit(
			long companyId, long orderId, String operatorType, long operatorId) {
		NormalOrders order =
				normalOrdersMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (order == null || !Boolean.TRUE.equals(order.getIsPresale())) {
			throw new ResourceException("预售订单不存在");
		}
		assertOperatorAllowed(order, companyId, orderId, operatorType, operatorId);
		OrderPresalePaymentNode deposit = requireDeposit(companyId, orderId);
		Map<String, Object> gate = new LinkedHashMap<>();
		gate.put("is_presale", true);
		gate.put("order_status", order.getOrderStatus());
		gate.put("company_id", companyId);
		gate.put("order_id", orderId);
		if (!OrderPresaleDepositRefundEligibility.canRefundDeposit(gate, deposit)) {
			throw new ResourceException("当前订单不可退定金");
		}
		int cash = cashOf(deposit);
		// ECX-11760：应退积分数用 point_use，point_fee 仅参与现金口径
		int point = deposit.getPointUse() == null ? 0 : Math.max(0, deposit.getPointUse());
		if (cash <= 0 && point <= 0) {
			throw new ResourceException("定金无可退金额");
		}
		OrderPresaleRefundPolicy.Decision decision =
				new OrderPresaleRefundPolicy.Decision(true, cash, point, false, 0, 0, false, true);
		long aftersalesBn =
				refundExecutor.execute(
						companyId, orderId, decision, "后管补退定金", operatorType, operatorId);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("order_id", orderId);
		out.put("aftersales_bn", aftersalesBn);
		out.put("refund_fee", cash);
		out.put("refund_point", point);
		out.put("refund_status", OrderPresaleDepositRefundEligibility.REFUND_PROCESSING);
		return out;
	}

	private void assertOperatorAllowed(
			NormalOrders order, long companyId, long orderId, String operatorType, long operatorId) {
		boolean supplierOperator = "supplier".equalsIgnoreCase(operatorType == null ? "" : operatorType.trim());
		boolean supplierOrder = "supplier".equalsIgnoreCase(order.getOrderHolder())
				|| "self_supplier".equalsIgnoreCase(order.getOrderHolder())
				|| (order.getSupplierId() != null && order.getSupplierId() > 0);
		if (!supplierOperator) {
			if (supplierOrder) {
				throw new ForbiddenException("供应商订单仅允许所属供应商退定金");
			}
			return;
		}
		if (!supplierOrder || operatorId <= 0 || operatorId > Integer.MAX_VALUE) {
			throw new ForbiddenException("无权操作该订单");
		}
		SupplierOrder ownedOrder = supplierOrderMapper.selectOne(
				new LambdaQueryWrapper<SupplierOrder>()
						.eq(SupplierOrder::getCompanyId, companyId)
						.eq(SupplierOrder::getOrderId, orderId)
						.eq(SupplierOrder::getSupplierId, operatorId)
						.last("LIMIT 1"));
		if (ownedOrder == null) {
			throw new ForbiddenException("无权操作该订单");
		}
	}

	private OrderPresalePaymentNode requireDeposit(long companyId, long orderId) {
		OrderPresalePaymentNode deposit =
				nodeMapper.selectOne(
						new LambdaQueryWrapper<OrderPresalePaymentNode>()
								.eq(OrderPresalePaymentNode::getCompanyId, companyId)
								.eq(OrderPresalePaymentNode::getOrderId, orderId)
								.eq(OrderPresalePaymentNode::getNodeType, "deposit")
								.last("LIMIT 1"));
		if (deposit == null) {
			throw new ResourceException("预售定金节点不存在");
		}
		return deposit;
	}

	static int cashOf(OrderPresalePaymentNode node) {
		int amount = node.getAmount() == null ? 0 : node.getAmount();
		int pointFee = node.getPointFee() == null ? 0 : node.getPointFee();
		int depositFee = node.getDepositFee() == null ? 0 : node.getDepositFee();
		return Math.max(0, amount - pointFee - depositFee);
	}
}
