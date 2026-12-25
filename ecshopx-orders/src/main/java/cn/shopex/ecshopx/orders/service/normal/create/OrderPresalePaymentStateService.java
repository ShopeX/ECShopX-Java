package cn.shopex.ecshopx.orders.service.normal.create;

import cn.shopex.ecshopx.common.dispatch.PresaleTailPayNoticeSchedulePort;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.service.resource.OrderPaidAssetConfirmService;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.audit.OrderAuditPaySuccessWriter;
import cn.shopex.ecshopx.orders.service.presale.OrderPresalePayableNodeResolver;
import cn.shopex.ecshopx.orders.service.presale.OrderPresaleSnapshotSupport;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.time.Instant;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

/**
 * 预售支付节点状态机（ECX-10800 / F-104 + C5 拍板流转）。
 *
 * <p>流转：deposit/full 节点支付完成 → PAYED；
 * 定金完成 → 订单 ADVANCE_PAY；尾款现金应付=0（积分/储值全额覆盖）时尾款节点
 * 同步自动完成并直接置订单 PAYED、清除 tail_pay_deadline，不经 TAIL_PAY；
 * 尾款仍有现金应付时按 ADVANCE_PAY→（进入尾款窗口）TAIL_PAY→PAYED。
 * 幂等（AC-005）：节点已 PAYED 的重复回调直接返回，不重复扣款/扣额度；
 * 已付但缺 trade_id 时允许回写支付单号。
 * 渠道支付单创建/回调挂载由编排层调用本服务（AC-003：0 元节点不建渠道单）。
 */
@Service
public class OrderPresalePaymentStateService {

	private final OrderPresalePaymentNodeMapper nodeMapper;

	private final NormalOrdersMapper orderMapper;

	private final ObjectProvider<PresaleTailPayNoticeSchedulePort> tailPayNoticeSchedulePort;

	private final ObjectProvider<PresaleLimitReservationPort> limitReservationPort;

	private final OrderPaidAssetConfirmService orderPaidAssetConfirmService;

	private OrderAuditPaySuccessWriter orderAuditPaySuccessWriter;

	public OrderPresalePaymentStateService(
			OrderPresalePaymentNodeMapper nodeMapper,
			NormalOrdersMapper orderMapper,
			ObjectProvider<PresaleTailPayNoticeSchedulePort> tailPayNoticeSchedulePort,
			ObjectProvider<PresaleLimitReservationPort> limitReservationPort,
			OrderCouponResourcePort orderCouponResourcePort,
			OrderPointResourcePort orderPointResourcePort,
			OrderQuotaResourcePort orderQuotaResourcePort) {
		this(
				nodeMapper,
				orderMapper,
				tailPayNoticeSchedulePort,
				limitReservationPort,
				new OrderPaidAssetConfirmService(
						orderCouponResourcePort, orderPointResourcePort, orderQuotaResourcePort));
	}

	@Autowired
	public OrderPresalePaymentStateService(
			OrderPresalePaymentNodeMapper nodeMapper,
			NormalOrdersMapper orderMapper,
			ObjectProvider<PresaleTailPayNoticeSchedulePort> tailPayNoticeSchedulePort,
			ObjectProvider<PresaleLimitReservationPort> limitReservationPort,
			OrderPaidAssetConfirmService orderPaidAssetConfirmService) {
		this.nodeMapper = nodeMapper;
		this.orderMapper = orderMapper;
		this.tailPayNoticeSchedulePort = tailPayNoticeSchedulePort;
		this.limitReservationPort = limitReservationPort;
		this.orderPaidAssetConfirmService = orderPaidAssetConfirmService;
	}

	@Autowired
	public void setOrderAuditPaySuccessWriter(OrderAuditPaySuccessWriter orderAuditPaySuccessWriter) {
		this.orderAuditPaySuccessWriter = orderAuditPaySuccessWriter;
	}

	/** 定金节点支付完成：PAYED + 订单流转（全额覆盖时联动完成尾款，C5 边界）。 */
	@Transactional(rollbackFor = Exception.class)
	public void completeDeposit(long companyId, long orderId) {
		completeDeposit(companyId, orderId, null);
	}

	@Transactional(rollbackFor = Exception.class)
	public void completeDeposit(long companyId, long orderId, String tradeId) {
		OrderPresalePaymentNode node = requireNode(companyId, orderId, "deposit");
		if (!markNodePayed(node, tradeId)) {
			retryConfirmIfOrderFullyPaid(companyId, orderId);
			return;
		}
		// 预售限购 consume 延后至尾款/全款付清（定金阶段不占额度终态）
		// 0 元节点由 10824 分摊产生：不建渠道支付单（AC-003），直接流转
		updateOrderPayStatus(orderId, "ADVANCE_PAY");
		completeTailIfFullyCovered(companyId, orderId);
		scheduleTailPayNoticeIfNeeded(companyId, orderId);
		maybeConsumeLimitWhenFullyPaid(companyId, orderId);
	}

	/** ECX-11315：定金完成且仍待付尾款时，按快照 tail_start 调度尾款支付通知。 */
	private void scheduleTailPayNoticeIfNeeded(long companyId, long orderId) {
		NormalOrders order =
				orderMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (order == null || !"ADVANCE_PAY".equals(order.getPayStatus())) {
			return;
		}
		Integer tailStart = OrderPresaleSnapshotSupport.tailStartEpoch(order.getPresaleSnapshot());
		if (tailStart == null || tailStart <= 0) {
			return;
		}
		PresaleTailPayNoticeSchedulePort port = tailPayNoticeSchedulePort.getIfAvailable();
		if (port == null) {
			return;
		}
		port.scheduleAtTailStart(companyId, orderId, tailStart);
	}

	/** 全款节点支付完成：PAYED + 订单 PAYED。 */
	@Transactional(rollbackFor = Exception.class)
	public void completeFull(long companyId, long orderId) {
		completeFull(companyId, orderId, null);
	}

	@Transactional(rollbackFor = Exception.class)
	public void completeFull(long companyId, long orderId, String tradeId) {
		OrderPresalePaymentNode node = requireNode(companyId, orderId, "full");
		if (!markNodePayed(node, tradeId)) {
			retryConfirmIfOrderFullyPaid(companyId, orderId);
			return;
		}
		updateOrderPayStatus(orderId, "PAYED");
		consumeLimitReservationIfPresent(companyId, orderId);
		scheduleConfirmPaidOrderAssetsAfterCommit(companyId, orderId, false);
	}

	/** 尾款节点支付完成：PAYED + 订单 PAYED（尾款窗口校验由创建支付单处负责）。 */
	@Transactional(rollbackFor = Exception.class)
	public void completeTail(long companyId, long orderId) {
		completeTail(companyId, orderId, null);
	}

	@Transactional(rollbackFor = Exception.class)
	public void completeTail(long companyId, long orderId, String tradeId) {
		OrderPresalePaymentNode node = requireNode(companyId, orderId, "tail");
		String depositTradeId = depositChannelTradeId(companyId, orderId);
		if (StringUtils.hasText(tradeId) && tradeId.trim().equals(depositTradeId)) {
			throw new ResourceException("尾款支付不能复用定金支付单号");
		}
		if (!markNodePayed(node, tradeId)) {
			retryConfirmIfOrderFullyPaid(companyId, orderId);
			return;
		}
		updateOrderPayStatus(orderId, "PAYED");
		consumeLimitReservationIfPresent(companyId, orderId);
		scheduleConfirmPaidOrderAssetsAfterCommit(companyId, orderId, false);
	}

	/**
	 * 尾款渠道支付成功：尾款节点仍 NOTPAY 时，ADVANCE_PAY 先 {@link #enterTailWindow}，再 {@link #completeTail}。
	 * 避免仅 peek 应付金额、未流转 TAIL_PAY 时回调/TradeFinish 落在 default 分支不完成尾款节点。
	 */
	@Transactional(rollbackFor = Exception.class)
	public void completeTailAfterChannelSuccess(long companyId, long orderId, String tradeId) {
		OrderPresalePaymentNode tail =
				nodeMapper.selectOne(
						new LambdaQueryWrapper<OrderPresalePaymentNode>()
								.eq(OrderPresalePaymentNode::getCompanyId, companyId)
								.eq(OrderPresalePaymentNode::getOrderId, orderId)
								.eq(OrderPresalePaymentNode::getNodeType, "tail")
								.last("LIMIT 1"));
		if (tail == null) {
			return;
		}
		String tailPayStatus = tail.getPayStatus() == null ? "" : tail.getPayStatus().trim();
		if ("CLOSED".equals(tailPayStatus)) {
			return;
		}
		if ("PAYED".equals(tailPayStatus)) {
			syncOrderPayedIfTailAlreadyPaid(companyId, orderId);
			return;
		}
		if (!"NOTPAY".equals(tailPayStatus)) {
			return;
		}
		NormalOrders order =
				orderMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (order == null) {
			return;
		}
		if ("CANCEL".equals(trimOrderStatus(order.getOrderStatus()))) {
			return;
		}
		String payStatus = order.getPayStatus() == null ? "" : order.getPayStatus().trim();
		if ("CLOSED".equals(payStatus)) {
			return;
		}
		if ("ADVANCE_PAY".equals(payStatus)) {
			enterTailWindow(companyId, orderId);
		} else if (!"TAIL_PAY".equals(payStatus)) {
			return;
		}
		completeTail(companyId, orderId, tradeId);
	}

	/**
	 * 尾款节点已 PAYED、主单仍非 PAYED 时补齐主单（半更新恢复）。已取消单不救活，由 TradeFinish 异常退款处理。
	 *
	 * @return 主单已为或已同步为 PAYED
	 */
	@Transactional(rollbackFor = Exception.class)
	public boolean syncOrderPayedIfTailAlreadyPaid(long companyId, long orderId) {
		NormalOrders order =
				orderMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (order == null) {
			return false;
		}
		if ("CANCEL".equals(trimOrderStatus(order.getOrderStatus()))) {
			return false;
		}
		String payStatus = order.getPayStatus() == null ? "" : order.getPayStatus().trim();
		if ("PAYED".equals(payStatus)) {
			retryConfirmIfOrderFullyPaid(companyId, orderId);
			return true;
		}
		OrderPresalePaymentNode tail =
				nodeMapper.selectOne(
						new LambdaQueryWrapper<OrderPresalePaymentNode>()
								.eq(OrderPresalePaymentNode::getCompanyId, companyId)
								.eq(OrderPresalePaymentNode::getOrderId, orderId)
								.eq(OrderPresalePaymentNode::getNodeType, "tail")
								.last("LIMIT 1"));
		if (tail == null || !"PAYED".equals(trimOrderStatus(tail.getPayStatus()))) {
			return false;
		}
		updateOrderPayStatus(orderId, "PAYED");
		scheduleConfirmPaidOrderAssetsAfterCommit(companyId, orderId, true);
		return true;
	}

	/** 进入尾款支付窗口：ADVANCE_PAY → TAIL_PAY（幂等，其他状态不动）。 */
	public void enterTailWindow(long companyId, long orderId) {
		LambdaUpdateWrapper<NormalOrders> u = new LambdaUpdateWrapper<>();
		u.eq(NormalOrders::getOrderId, orderId)
				.eq(NormalOrders::getCompanyId, companyId)
				.eq(NormalOrders::getPayStatus, "ADVANCE_PAY");
		u.set(NormalOrders::getPayStatus, "TAIL_PAY");
		u.set(NormalOrders::getUpdateTime, (int) (Instant.now().getEpochSecond()));
		orderMapper.update(null, u);
	}

	/** 共用建单入口：只认平台订单及待付节点，不从支付入参推断节点。 */
	public String resolveTradeNodeType(long companyId, long orderId, int payFee, String payType) {
		NormalOrders order = orderMapper.selectOne(new LambdaQueryWrapper<NormalOrders>()
				.eq(NormalOrders::getCompanyId, companyId)
				.eq(NormalOrders::getOrderId, orderId));
		if (order == null || !Boolean.TRUE.equals(order.getIsPresale())) {
			return null;
		}
		String nodeType = OrderPresalePayableNodeResolver.resolveFromOrder(order);
		if (nodeType == null || "CANCEL".equals(trimOrderStatus(order.getOrderStatus()))) {
			throw new ResourceException("当前预售订单不需要支付");
		}
		if ("tail".equals(nodeType)) {
			Integer start = OrderPresaleSnapshotSupport.tailStartEpoch(order.getPresaleSnapshot());
			Integer end = OrderPresaleSnapshotSupport.tailEndEpoch(order.getPresaleSnapshot());
			long now = Instant.now().getEpochSecond();
			if (start == null || end == null || now < start || now > end) {
				throw new ResourceException("不在尾款支付时间内");
			}
		}
		OrderPresalePaymentNode node = requireNode(companyId, orderId, nodeType);
		if (!"NOTPAY".equals(node.getPayStatus())) {
			throw new ResourceException("当前预售节点不需要支付");
		}
		int cash = cashPayable(node);
		if ("point".equals(payType) ? cash != 0 : cash != payFee) {
			throw new ResourceException("预售支付金额与节点应付金额不一致");
		}
		return nodeType;
	}

	/** 节点现金应付 = 节点应付 − 积分抵扣 − 储值抵扣（AC-003/005）。 */
	public int cashPayable(OrderPresalePaymentNode node) {
		int amount = node.getAmount() == null ? 0 : node.getAmount();
		int pointFee = node.getPointFee() == null ? 0 : node.getPointFee();
		int depositFee = node.getDepositFee() == null ? 0 : node.getDepositFee();
		return Math.max(0, amount - pointFee - depositFee);
	}

	/** 指定节点现金应付；节点不存在返回 0（线下转账凭证按节点记账用）。 */
	public int cashPayableOf(long companyId, long orderId, String nodeType) {
		OrderPresalePaymentNode node = nodeMapper.selectOne(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getCompanyId, companyId)
				.eq(OrderPresalePaymentNode::getOrderId, orderId)
				.eq(OrderPresalePaymentNode::getNodeType, nodeType));
		return node == null ? 0 : cashPayable(node);
	}

	public boolean isBoundPaidTrade(long companyId, long orderId, String tradeId) {
		return nodeMapper.exists(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getCompanyId, companyId)
				.eq(OrderPresalePaymentNode::getOrderId, orderId)
				.eq(OrderPresalePaymentNode::getTradeId, tradeId)
				.eq(OrderPresalePaymentNode::getPayStatus, "PAYED"));
	}

	/** 定金节点已付时对应的渠道 {@code trade_id}；否则 {@code null}（等额尾款与定金用单号区分）。 */
	public String depositChannelTradeId(long companyId, long orderId) {
		OrderPresalePaymentNode node =
				nodeMapper.selectOne(
						new LambdaQueryWrapper<OrderPresalePaymentNode>()
								.eq(OrderPresalePaymentNode::getCompanyId, companyId)
								.eq(OrderPresalePaymentNode::getOrderId, orderId)
								.eq(OrderPresalePaymentNode::getNodeType, "deposit")
								.last("LIMIT 1"));
		if (node == null || !"PAYED".equals(node.getPayStatus())) {
			return null;
		}
		String tid = node.getTradeId();
		return StringUtils.hasText(tid) ? tid.trim() : null;
	}

	/** 创建订单后完成无需现金支付的节点，不创建渠道支付单。 */
	@Transactional(rollbackFor = Exception.class)
	public void completeZeroCashNodeIfNeeded(long companyId, long orderId, String nodeType) {
		OrderPresalePaymentNode node = requireNode(companyId, orderId, nodeType);
		if ("PAYED".equals(node.getPayStatus()) || cashPayable(node) > 0) {
			return;
		}
		if ("deposit".equals(nodeType)) {
			completeDeposit(companyId, orderId);
		} else if ("full".equals(nodeType)) {
			completeFull(companyId, orderId);
		}
	}

	private void completeTailIfFullyCovered(long companyId, long orderId) {
		OrderPresalePaymentNode tail = nodeMapper.selectOne(new LambdaQueryWrapper<OrderPresalePaymentNode>()
				.eq(OrderPresalePaymentNode::getCompanyId, companyId)
				.eq(OrderPresalePaymentNode::getOrderId, orderId)
				.eq(OrderPresalePaymentNode::getNodeType, "tail"));
		if (tail == null) {
			return;
		}
		if ("PAYED".equals(tail.getPayStatus())) {
			retryConfirmIfOrderFullyPaid(companyId, orderId);
			return;
		}
		if (cashPayable(tail) > 0) {
			return;
		}
		// C5 边界：尾款现金应付=0（积分/储值全额覆盖）→ 同步完成，不经 TAIL_PAY；无渠道单故 trade_id 为空
		int now = (int) Instant.now().getEpochSecond();
		LambdaUpdateWrapper<OrderPresalePaymentNode> u = new LambdaUpdateWrapper<>();
		u.eq(OrderPresalePaymentNode::getId, tail.getId())
				.eq(OrderPresalePaymentNode::getPayStatus, "NOTPAY");
		u.set(OrderPresalePaymentNode::getPayStatus, "PAYED");
		u.set(OrderPresalePaymentNode::getPayTime, now);
		u.set(OrderPresalePaymentNode::getUpdated, now);
		nodeMapper.update(null, u);
		// 全额覆盖时尾款无现金应付：清除超时扫描截止时间
		LambdaUpdateWrapper<NormalOrders> ou = new LambdaUpdateWrapper<>();
		ou.eq(NormalOrders::getOrderId, orderId);
		ou.set(NormalOrders::getPayStatus, "PAYED");
		ou.set(NormalOrders::getTailPayDeadline, null);
		ou.set(NormalOrders::getUpdateTime, now);
		orderMapper.update(null, ou);
		scheduleConfirmPaidOrderAssetsAfterCommit(companyId, orderId, false);
	}

	/**
	 * 幂等标记节点已付：已 PAYED 返回 false（AC-005 重复回调不重复处理）；
	 * 已付但缺 trade_id 且本次带了 tradeId 时回写。
	 */
	private boolean markNodePayed(OrderPresalePaymentNode node, String tradeId) {
		String tid = StringUtils.hasText(tradeId) ? tradeId.trim() : null;
		if ("PAYED".equals(node.getPayStatus())) {
			if (tid != null && !StringUtils.hasText(node.getTradeId())) {
				LambdaUpdateWrapper<OrderPresalePaymentNode> fill = new LambdaUpdateWrapper<>();
				fill.eq(OrderPresalePaymentNode::getId, node.getId())
						.isNull(OrderPresalePaymentNode::getTradeId)
						.set(OrderPresalePaymentNode::getTradeId, tid)
						.set(OrderPresalePaymentNode::getUpdated, (int) Instant.now().getEpochSecond());
				nodeMapper.update(null, fill);
			}
			return false;
		}
		if (cashPayable(node) > 0 && tid == null) {
			throw new ResourceException("预售节点现金支付缺少支付单号: " + node.getNodeType());
		}
		int now = (int) Instant.now().getEpochSecond();
		LambdaUpdateWrapper<OrderPresalePaymentNode> u = new LambdaUpdateWrapper<>();
		u.eq(OrderPresalePaymentNode::getId, node.getId())
				.eq(OrderPresalePaymentNode::getPayStatus, "NOTPAY");
		u.set(OrderPresalePaymentNode::getPayStatus, "PAYED");
		u.set(OrderPresalePaymentNode::getPayTime, now);
		u.set(OrderPresalePaymentNode::getUpdated, now);
		if (tid != null) {
			u.set(OrderPresalePaymentNode::getTradeId, tid);
		}
		return nodeMapper.update(null, u) > 0;
	}

	private void updateOrderPayStatus(long orderId, String payStatus) {
		LambdaUpdateWrapper<NormalOrders> u = new LambdaUpdateWrapper<>();
		u.eq(NormalOrders::getOrderId, orderId);
		u.set(NormalOrders::getPayStatus, payStatus);
		// 全款付清时同步 order_status=PAYED（镜像普通订单已付状态，供列表 Tab 条件命中）
		if ("PAYED".equals(payStatus)) {
			u.set(NormalOrders::getOrderStatus, "PAYED");
		}
		u.set(NormalOrders::getUpdateTime, (int) (Instant.now().getEpochSecond()));
		orderMapper.update(null, u);
		if ("PAYED".equals(payStatus) && orderAuditPaySuccessWriter != null) {
			NormalOrders row =
					orderMapper.selectOne(
							new LambdaQueryWrapper<NormalOrders>()
									.eq(NormalOrders::getOrderId, orderId)
									.last("LIMIT 1"));
			if (row != null && row.getCompanyId() != null) {
				orderAuditPaySuccessWriter.applyWhenFulfillable(row.getCompanyId(), orderId);
			}
		}
	}

	private void consumeLimitReservationIfPresent(long companyId, long orderId) {
		PresaleLimitReservationPort port = limitReservationPort.getIfAvailable();
		if (port != null) {
			port.consume(companyId, orderId);
		}
	}

	private void retryConfirmIfOrderFullyPaid(long companyId, long orderId) {
		NormalOrders order =
				orderMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (order == null) {
			return;
		}
		String payStatus = order.getPayStatus() == null ? "" : order.getPayStatus().trim();
		if (!"PAYED".equals(payStatus)) {
			return;
		}
		scheduleConfirmPaidOrderAssetsAfterCommit(companyId, orderId, true);
	}

	private void scheduleConfirmPaidOrderAssetsAfterCommit(
			long companyId, long orderId, boolean pendingOnly) {
		Runnable confirm = () -> confirmPaidOrderAssets(companyId, orderId, pendingOnly);
		if (TransactionSynchronizationManager.isSynchronizationActive()
				&& TransactionSynchronizationManager.isActualTransactionActive()) {
			TransactionSynchronizationManager.registerSynchronization(
					new TransactionSynchronization() {
						@Override
						public void afterCommit() {
							confirm.run();
						}
					});
			return;
		}
		confirm.run();
	}

	/** 预售仅在全款或尾款完成后确认券/积分/限购；确认失败抛错，订单保持已支付，允许重试。 */
	private void confirmPaidOrderAssets(long companyId, long orderId, boolean pendingOnly) {
		NormalOrders order =
				orderMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (order == null) {
			return;
		}
		if ("offline_pay".equals(order.getPayType() == null ? "" : order.getPayType().trim())) {
			return;
		}
		long userId = order.getUserId() == null ? 0L : order.getUserId();
		int point = order.getPointUse() == null ? 0 : Math.max(0, order.getPointUse());
		orderPaidAssetConfirmService.confirmUnconfirmedPaidOrderAssets(companyId, userId, orderId, point);
	}

	/** 定金阶段仅当主单已全额付清（尾款 0 元覆盖等）时消耗预售限购占坑。 */
	private void maybeConsumeLimitWhenFullyPaid(long companyId, long orderId) {
		NormalOrders order =
				orderMapper.selectOne(
						new LambdaQueryWrapper<NormalOrders>()
								.eq(NormalOrders::getCompanyId, companyId)
								.eq(NormalOrders::getOrderId, orderId)
								.last("LIMIT 1"));
		if (order == null) {
			return;
		}
		String payStatus = order.getPayStatus() == null ? "" : order.getPayStatus().trim();
		if ("PAYED".equals(payStatus)) {
			consumeLimitReservationIfPresent(companyId, orderId);
		}
	}

	private static String trimOrderStatus(String status) {
		return status == null ? "" : status.trim();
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
