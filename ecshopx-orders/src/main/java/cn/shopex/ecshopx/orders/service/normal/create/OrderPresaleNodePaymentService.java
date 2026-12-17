package cn.shopex.ecshopx.orders.service.normal.create;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 预售节点金额/抵扣落库（ECX-10824 / F-206，方案 A）。
 *
 * <p>营销优惠计算完成后：
 * · {@link #applyPayable} 将 A/D/T 写入节点（deposit/tail 双节点；full 单节点）；
 * · {@link #applyDeductions} 付定金时一次性写入积分/储值分摊快照（AC-007，
 *   尾款节点积分预写、支付时不得再用积分，AC-004）。
 * 退款按节点快照执行不重算（10826）。订单快照增量更新由调用方合并 presale_snapshot。
 */
@Service
public class OrderPresaleNodePaymentService {

	private final OrderPresalePaymentNodeMapper nodeMapper;

	public OrderPresaleNodePaymentService(OrderPresalePaymentNodeMapper nodeMapper) {
		this.nodeMapper = nodeMapper;
	}

	/** 节点应付落库：deposit 预售写 deposit(D)+tail(T) 双节点；full 写 full(A)。运费 0。 */
	@Transactional(rollbackFor = Exception.class)
	public void applyPayable(long companyId, long orderId, String presaleType, int a, int d, int t) {
		applyPayable(companyId, orderId, presaleType, a, d, t, 0, null);
	}

	/**
	 * 节点应付落库（含运费，ECX-10829 / F-208）：
	 * deposit 预售 = deposit(D)+tail(T+运费)；full = full(A+运费)；自提免配送运费。
	 *
	 * @param deliveryType express/ziti（null 按 express）
	 */
	@Transactional(rollbackFor = Exception.class)
	public void applyPayable(
			long companyId, long orderId, String presaleType, int a, int d, int t,
			int freightFee, String deliveryType) {
		int now = (int) Instant.now().getEpochSecond();
		int[] nodeFreight = PresaleFreightPolicy.nodeFreight(presaleType, deliveryType, freightFee);
		if ("deposit".equals(presaleType)) {
			updateAmount(companyId, orderId, "deposit", d + nodeFreight[0], now);
			updateAmount(companyId, orderId, "tail", t + nodeFreight[1], now);
		} else {
			updateAmount(companyId, orderId, "full", a + nodeFreight[0], now);
		}
	}

	/**
	 * 抵扣分摊落库（AC-005/007 + ECX-11760）：积分个数与抵扣金额分列写入；储值按节点现金上限钳制。
	 *
	 * @param pDepositUse      定金节点积分抵扣个数（{@code point_use}）
	 * @param pDepositFee      定金节点积分抵扣金额（分，{@code point_fee}）
	 * @param pTailUse         尾款节点积分抵扣个数（预写快照）
	 * @param pTailFee         尾款节点积分抵扣金额（分，预写快照）
	 * @param balanceOnDeposit 定金节点储值抵扣（分，入参为申请值，落库前钳制）
	 * @param balanceOnTail    尾款节点储值抵扣（分，同上）
	 */
	@Transactional(rollbackFor = Exception.class)
	public void applyDeductions(
			long companyId,
			long orderId,
			String presaleType,
			int d,
			int t,
			int pDepositUse,
			int pDepositFee,
			int pTailUse,
			int pTailFee,
			int balanceOnDeposit,
			int balanceOnTail) {
		int now = (int) Instant.now().getEpochSecond();
		if ("deposit".equals(presaleType)) {
			OrderPresalePaymentNode depositNode = requireNode(companyId, orderId, "deposit");
			int depositBalance = PresaleNodeMath.clampBalance(d, pDepositFee, balanceOnDeposit);
			depositNode.setPointUse(Math.max(0, pDepositUse));
			depositNode.setPointFee(Math.max(0, pDepositFee));
			depositNode.setDepositUse(depositBalance);
			depositNode.setDepositFee(depositBalance);
			depositNode.setUpdated(now);
			nodeMapper.updateById(depositNode);

			OrderPresalePaymentNode tailNode = requireNode(companyId, orderId, "tail");
			int tailBalance = PresaleNodeMath.clampBalance(t, pTailFee, balanceOnTail);
			// 尾款节点积分仅预写快照，支付时不得再次使用积分（AC-004）
			tailNode.setPointUse(Math.max(0, pTailUse));
			tailNode.setPointFee(Math.max(0, pTailFee));
			tailNode.setDepositUse(tailBalance);
			tailNode.setDepositFee(tailBalance);
			tailNode.setUpdated(now);
			nodeMapper.updateById(tailNode);
		} else {
			OrderPresalePaymentNode fullNode = requireNode(companyId, orderId, "full");
			int fullAmount = fullNode.getAmount() == null ? 0 : fullNode.getAmount();
			// splitPoints(D=0) 将积分全在 pTail* 槽；全款单节点取 pDeposit+pTail 与预览一致
			int pointUseOnFull = Math.max(0, pDepositUse) + Math.max(0, pTailUse);
			int pointFeeOnFull = Math.max(0, pDepositFee) + Math.max(0, pTailFee);
			int balance = PresaleNodeMath.clampBalance(fullAmount, pointFeeOnFull, balanceOnDeposit);
			fullNode.setPointUse(pointUseOnFull);
			fullNode.setPointFee(pointFeeOnFull);
			fullNode.setDepositUse(balance);
			fullNode.setDepositFee(balance);
			fullNode.setUpdated(now);
			nodeMapper.updateById(fullNode);
		}
	}

	private void updateAmount(long companyId, long orderId, String nodeType, int amount, int now) {
		OrderPresalePaymentNode node = requireNode(companyId, orderId, nodeType);
		node.setAmount(amount);
		node.setUpdated(now);
		nodeMapper.updateById(node);
	}

	private OrderPresalePaymentNode requireNode(long companyId, long orderId, String nodeType) {
		OrderPresalePaymentNode node = nodeMapper.selectOne(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getCompanyId, companyId)
				.eq(OrderPresalePaymentNode::getOrderId, orderId)
				.eq(OrderPresalePaymentNode::getNodeType, nodeType));
		if (node == null) {
			throw new ResourceException("预售支付节点不存在: " + nodeType);
		}
		return node;
	}
}
