package cn.shopex.ecshopx.orders.service.presale;

import cn.shopex.ecshopx.aftersales.service.AftersalesShopPartialCancelCreateService;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.aftersales.domain.AftersalesRefund;
import cn.shopex.ecshopx.aftersales.mapper.AftersalesRefundMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 预售退款执行器（ECX-10826/10807 退款落地，§8 拍板：复用售后 ONLY_REFUND 体系）。
 *
 * <p>链路：createForShopPartialCancel（全明细整单口径建 ONLY_REFUND 单）
 * → autoApproveOnlyRefund（自动通过，退款金额=节点快照现金合计、积分=节点分摊快照）。
 * 已知简化（矩阵 §6 记录）：售后明细行金额按整单行金额记账，实际渠道退款金额
 * 以 autoApproveOnlyRefund 传入的节点金额为准；行级精确分摊待售后侧支持按金额部分退款后收敛。
 * 渠道失败进入现有售后可重试状态（F-207 边界），本执行器不重复发起。
 */
@Service
public class OrdersPresaleRefundExecutor {

	private static final Logger log = LoggerFactory.getLogger(OrdersPresaleRefundExecutor.class);

	private final AftersalesShopPartialCancelCreateService aftersalesCreateService;

	private final NormalOrdersMapper orderMapper;

	private final NormalOrdersItemsMapper itemsMapper;
	private final AftersalesRefundMapper refundMapper;
	private final OrderPresaleNodeRefundMarker nodeRefundMarker;

	public OrdersPresaleRefundExecutor(
			AftersalesShopPartialCancelCreateService aftersalesCreateService,
			NormalOrdersMapper orderMapper,
			NormalOrdersItemsMapper itemsMapper,
			AftersalesRefundMapper refundMapper,
			OrderPresaleNodeRefundMarker nodeRefundMarker) {
		this.aftersalesCreateService = aftersalesCreateService;
		this.orderMapper = orderMapper;
		this.itemsMapper = itemsMapper;
		this.refundMapper = refundMapper;
		this.nodeRefundMarker = nodeRefundMarker;
	}

	/**
	 * 按退款裁决发起 ONLY_REFUND 售后并自动通过（系统超时等）。
	 *
	 * @return 售后单号
	 */
	public long execute(
			long companyId, long orderId, OrderPresaleRefundPolicy.Decision decision, String reason) {
		return execute(companyId, orderId, decision, reason, "system", 0L);
	}

	/**
	 * 按退款裁决发起 ONLY_REFUND 售后并自动通过（免审；后管补退定金可带操作者）。
	 *
	 * @return 售后单号
	 */
	public long execute(
			long companyId,
			long orderId,
			OrderPresaleRefundPolicy.Decision decision,
			String reason,
			String operatorType,
			long operatorId) {
		if (decision == null || (!decision.refundDeposit() && !decision.refundTail())) {
			throw new ResourceException("退款裁决无可退金额");
		}
		NormalOrders order = orderMapper.selectOne(new LambdaQueryWrapper<NormalOrders>()
				.eq(NormalOrders::getCompanyId, companyId)
				.eq(NormalOrders::getOrderId, orderId));
		if (order == null || order.getUserId() == null) {
			throw new ResourceException("预售订单不存在或缺少用户");
		}
		String nodeTypes = nodeTypes(order, decision);
		long activeRefunds = refundMapper.selectCount(new LambdaQueryWrapper<AftersalesRefund>()
				.eq(AftersalesRefund::getCompanyId, companyId)
				.eq(AftersalesRefund::getOrderId, orderId)
				.eq(AftersalesRefund::getPresaleNodeTypes, nodeTypes)
				.in(AftersalesRefund::getRefundStatus, "READY", "AUDIT_SUCCESS", "PROCESSING", "CHANGE"));
		if (activeRefunds > 0) {
			throw new ResourceException("预售订单退款已提交，请勿重复操作");
		}
		int targetCash = (decision.refundDeposit() ? decision.depositCash() : 0)
				+ (decision.refundTail() ? decision.tailCash() : 0);
		int targetPoint = (decision.refundDeposit() ? decision.depositPointFee() : 0)
				+ (decision.refundTail() ? decision.tailPointFee() : 0);
		if (targetCash <= 0 && targetPoint <= 0) {
			throw new ResourceException("退款金额为零，无需发起售后");
		}

			String opType = operatorType == null || operatorType.isBlank() ? "system" : operatorType.trim();
			List<Map<String, Object>> detail = fullLinesDetail(companyId, orderId);
			// 传入节点快照上限：明细行合计可能低于节点金额（积分分摊不一致），建单后由 autoApprove 以节点金额为准
			Map<String, Object> created =
					aftersalesCreateService.createForShopPartialCancel(
							companyId,
							orderId,
							order.getUserId(),
							0L,
							opType,
							operatorId,
							reason,
							detail,
							targetCash,
							targetPoint);
			long aftersalesBn = Long.parseLong(String.valueOf(created.get("aftersales_bn")));
			aftersalesCreateService.setPresaleRefundNodeTypes(companyId, aftersalesBn, nodeTypes);
			// 预售：允许节点快照金额高于建单明细行合计；普通部分取消仍走 8 参重载（严格上限）
			aftersalesCreateService.autoApproveOnlyRefund(
					companyId,
					aftersalesBn,
					targetCash,
					targetPoint,
					0,
					opType,
					operatorId,
					order.getUserId(),
					true);
		if (decision.refundDeposit()) {
			nodeRefundMarker.markDepositProcessing(companyId, orderId);
		}
		log.info("[presale-refund] orderId={} aftersalesBn={} cash={} point={}", orderId, aftersalesBn, targetCash, targetPoint);
		return aftersalesBn;
	}

	private static String nodeTypes(NormalOrders order, OrderPresaleRefundPolicy.Decision decision) {
		StringJoiner nodes = new StringJoiner(",");
		if (decision.refundDeposit()) nodes.add("deposit");
		if (decision.refundTail()) nodes.add("full".equals(presaleType(order)) ? "full" : "tail");
		return nodes.toString();
	}

	private static String presaleType(NormalOrders order) {
		return order.getPresaleSnapshot() != null
				&& order.getPresaleSnapshot().contains("\"presale_type\":\"full\"")
				? "full"
				: "deposit";
	}

	/** 全明细整单口径：每行 {id=明细行id, num=行购买数}。 */
	private List<Map<String, Object>> fullLinesDetail(long companyId, long orderId) {
		List<NormalOrdersItems> lines = itemsMapper.selectList(new LambdaQueryWrapper<NormalOrdersItems>()
				.eq(NormalOrdersItems::getCompanyId, companyId)
				.eq(NormalOrdersItems::getOrderId, orderId));
		if (lines.isEmpty()) {
			throw new ResourceException("订单明细为空，无法发起退款");
		}
		List<Map<String, Object>> detail = new ArrayList<>();
		for (NormalOrdersItems line : lines) {
			if (line.getId() == null || line.getNum() == null || line.getNum() <= 0) {
				continue;
			}
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("id", line.getId());
			row.put("num", line.getNum());
			detail.add(row);
		}
		if (detail.isEmpty()) {
			throw new ResourceException("订单明细为空，无法发起退款");
		}
		return detail;
	}
}
