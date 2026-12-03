package cn.shopex.ecshopx.orders.service.normal.create;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.OrderPresaleStockReleasePort;
import cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort;
import cn.shopex.ecshopx.common.port.order.OrderProcessLogPublishPort;
import cn.shopex.ecshopx.orders.domain.CancelOrders;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.mapper.CancelOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresaleRefundPolicy;
import cn.shopex.ecshopx.orders.service.presale.OrdersPresaleRefundExecutor;
import cn.shopex.ecshopx.orders.service.NormalOrderCronService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 预售尾款超时处理（ECX-10807 / F-107 + N1）。
 *
 * <p>扫描 tail_pay_deadline 到期且尾款未付的预售订单（并入现有订单超时关单 job 调用，
 * 不新增 xxl-job 条目，2026-11-05 拍板；异常隔离在单订单处理内）：
 * · 关闭尾款节点（pay_status=CLOSED，截止后不得继续支付，F-107 边界）；
 * · 按定金可退配置裁决定金（{@link OrderPresaleRefundPolicy#decide}，AC-001/002）；
 * · 订单关闭（order_status=CANCEL）。
 * 退款执行走售后 ONLY_REFUND 体系（§8 拍板），由编排层接 {@code PresaleRefundExecutor} 落地；
 * 周期判断 {@link #inTailWindow} 供退款/取消处理复用（「不退定金」边界，任务注记）。
 */
@Service
public class OrderPresaleTailTimeoutService {

	private static final Logger log = LoggerFactory.getLogger(OrderPresaleTailTimeoutService.class);

	private final OrderPresalePaymentNodeMapper nodeMapper;

	private final NormalOrdersMapper orderMapper;

	private final ObjectMapper objectMapper;

	private final OrdersPresaleRefundExecutor refundExecutor;

	private final OrderAssociationsMapper orderAssociationsMapper;

	private final OrderPresaleStockReleasePort presaleStockReleasePort;
	private final CancelOrdersMapper cancelOrdersMapper;
	private final OrderProcessLogPublishPort orderProcessLogPublishPort;
	private final NormalOrderCronService normalOrderCronService;

	private final ObjectProvider<PresaleLimitReservationPort> presaleLimitReservationPort;

	public OrderPresaleTailTimeoutService(
			OrderPresalePaymentNodeMapper nodeMapper,
			NormalOrdersMapper orderMapper,
			ObjectMapper objectMapper,
			OrdersPresaleRefundExecutor refundExecutor,
			OrderAssociationsMapper orderAssociationsMapper,
			OrderPresaleStockReleasePort presaleStockReleasePort,
			CancelOrdersMapper cancelOrdersMapper,
			OrderProcessLogPublishPort orderProcessLogPublishPort,
			NormalOrderCronService normalOrderCronService,
			ObjectProvider<PresaleLimitReservationPort> presaleLimitReservationPort) {
		this.nodeMapper = nodeMapper;
		this.orderMapper = orderMapper;
		this.objectMapper = objectMapper;
		this.refundExecutor = refundExecutor;
		this.orderAssociationsMapper = orderAssociationsMapper;
		this.presaleStockReleasePort = presaleStockReleasePort;
		this.cancelOrdersMapper = cancelOrdersMapper;
		this.orderProcessLogPublishPort = orderProcessLogPublishPort;
		this.normalOrderCronService = normalOrderCronService;
		this.presaleLimitReservationPort = presaleLimitReservationPort;
	}

	/** 扫描并处理超时订单，返回处理条数。 */
	public int processTimeoutOrders(int now, int limit) {
		List<NormalOrders> overdue = orderMapper.selectList(new LambdaQueryWrapper<NormalOrders>()
				.eq(NormalOrders::getIsPresale, true)
				.eq(NormalOrders::getOrderClass, "normal")
				.eq(NormalOrders::getOrderStatus, "NOTPAY")
				.in(NormalOrders::getPayStatus, "ADVANCE_PAY", "TAIL_PAY")
				.isNotNull(NormalOrders::getTailPayDeadline)
				.lt(NormalOrders::getTailPayDeadline, now)
				.last("LIMIT " + Math.max(1, limit)));
		int processed = 0;
		for (NormalOrders order : overdue) {
			try {
				handleTimeout(order, now);
				processed++;
			} catch (Exception e) {
				log.error("[presale-tail-timeout] orderId={} failed", order.getOrderId(), e);
			}
		}
		return processed;
	}

	/** 单订单超时处理：关尾款节点 → 退款裁决 → 订单关闭。 */
	@Transactional(rollbackFor = Exception.class)
	public OrderPresaleRefundPolicy.Decision handleTimeout(NormalOrders order, int now) {
		OrderPresalePaymentNode deposit = requireNode(order.getCompanyId(), order.getOrderId(), "deposit");
		OrderPresalePaymentNode tail = requireNode(order.getCompanyId(), order.getOrderId(), "tail");
		if (!"NOTPAY".equals(tail.getPayStatus())) {
			throw new ResourceException("尾款节点已非待付，跳过超时关闭");
		}
		boolean depositRefundable = readDepositRefundable(order.getPresaleSnapshot());
		OrderPresaleRefundPolicy.Decision decision =
				OrderPresaleRefundPolicy.decide(OrderPresaleRefundPolicy.Scenario.TAIL_TIMEOUT, depositRefundable, deposit, tail);

		// 退款先落地（ECX-10826）：裁决退定金时经售后 ONLY_REFUND 自动退（渠道失败进现有可重试态）。
		// 放在关单之前：退款依赖订单现有状态与成功交易单，关单后再发起会取不到支付信息。
		if (decision.refundDeposit() && (decision.depositCash() > 0 || decision.depositPointFee() > 0)) {
			refundExecutor.execute(
					order.getCompanyId(), order.getOrderId(), decision, "预售尾款超时，自动退定金");
		}

		// 关闭尾款节点：截止后不得继续支付（F-107 边界）
		LambdaUpdateWrapper<OrderPresalePaymentNode> tu = new LambdaUpdateWrapper<>();
		tu.eq(OrderPresalePaymentNode::getId, tail.getId())
				.eq(OrderPresalePaymentNode::getPayStatus, "NOTPAY");
		tu.set(OrderPresalePaymentNode::getPayStatus, "CLOSED");
		tu.set(OrderPresalePaymentNode::getUpdated, now);
		nodeMapper.update(null, tu);

		// 订单关闭：pay_status 同步 CLOSED、清尾款截止，避免超时扫描每分钟重复命中同一单
		LambdaUpdateWrapper<NormalOrders> ou = new LambdaUpdateWrapper<>();
		ou.eq(NormalOrders::getOrderId, order.getOrderId())
				.in(NormalOrders::getPayStatus, "ADVANCE_PAY", "TAIL_PAY");
		ou.set(NormalOrders::getOrderStatus, "CANCEL");
		ou.set(NormalOrders::getPayStatus, "CLOSED");
		ou.set(NormalOrders::getTailPayDeadline, null);
		ou.set(NormalOrders::getUpdateTime, now);
		orderMapper.update(null, ou);

		// 关联单状态与主单对齐（普通取消路径同样两表同改，否则列表/详情口径不一致）
		orderAssociationsMapper.update(
				null,
				new LambdaUpdateWrapper<OrderAssociations>()
						.eq(OrderAssociations::getCompanyId, order.getCompanyId())
						.eq(OrderAssociations::getOrderId, order.getOrderId())
						.set(OrderAssociations::getOrderStatus, "CANCEL"));

		writeTimeoutCancelRecord(order, now);
		PresaleLimitReservationPort limitPort = presaleLimitReservationPort.getIfAvailable();
		if (limitPort != null) {
			limitPort.release(order.getCompanyId(), order.getOrderId());
		}
		normalOrderCronService.applyPresaleTimeoutCancelSideEffects(order);
		publishTimeoutCancelLog(order);
		releasePresaleStock(order.getPresaleSnapshot());
		return decision;
	}

	/** 回补预售库存：下单在预售库存池扣减（普通库存未参与），关单必须原池归还。 */
	private void writeTimeoutCancelRecord(NormalOrders order, int now) {
		CancelOrders cancel = new CancelOrders();
		cancel.setOrderId(order.getOrderId());
		cancel.setCompanyId(order.getCompanyId());
		cancel.setSupplierId(order.getSupplierId() == null ? 0L : order.getSupplierId());
		cancel.setShopId(order.getShopId() == null ? 0L : order.getShopId());
		cancel.setUserId(order.getUserId());
		cancel.setDistributorId(order.getDistributorId() == null ? 0L : order.getDistributorId());
		cancel.setOrderType(order.getOrderType());
		cancel.setTotalFee(parseMoney(order.getTotalFee()));
		cancel.setPoint(order.getPoint() == null ? 0 : order.getPoint());
		cancel.setPayType(order.getPayType());
		cancel.setProgress(3);
		cancel.setCancelFrom("system");
		cancel.setCancelReason("预售尾款超时");
		cancel.setRefundStatus("PROCESSING");
		cancel.setCreateTime(now);
		cancel.setUpdateTime(now);
		cancelOrdersMapper.insert(cancel);
	}

	private void publishTimeoutCancelLog(NormalOrders order) {
		Map<String, Object> log = new LinkedHashMap<>();
		log.put("order_id", order.getOrderId());
		log.put("company_id", order.getCompanyId());
		log.put("operator_type", "system");
		log.put("operator_id", 0L);
		log.put("remarks", "订单取消");
		log.put("detail", "订单单号：" + order.getOrderId() + "，预售尾款超时取消");
		log.put("supplier_id", 0L);
		log.put("is_show", true);
		orderProcessLogPublishPort.publish(log);
	}

	private static long parseMoney(String raw) {
		if (raw == null || raw.isBlank()) return 0L;
		try { return new java.math.BigDecimal(raw.trim()).setScale(0, java.math.RoundingMode.HALF_UP).longValue(); }
		catch (NumberFormatException e) { return 0L; }
	}

	private void releasePresaleStock(String presaleSnapshotJson) {
		MapSnapshot snapshot = readSnapshot(presaleSnapshotJson);
		if (snapshot == null || snapshot.items == null || snapshot.items.isEmpty()) {
			return;
		}
		for (Map.Entry<Long, Integer> e : snapshot.items.entrySet()) {
			if (e.getKey() == null || e.getKey() <= 0L || e.getValue() == null || e.getValue() <= 0) {
				continue;
			}
			presaleStockReleasePort.release(e.getKey(), e.getValue());
		}
	}

	/**
	 * 周期判断（可复用）：now ∈ [tail_start, tail_end] 视为尾款支付周期内。
	 *
	 * <p>「不退定金」规则以此为边界；快照缺失（历史数据/解析失败）按不在周期内处理
	 * （偏向 C2 拍板的一律退定金）。
	 */
	public boolean inTailWindow(String presaleSnapshotJson, int now) {
		MapSnapshot snapshot = readSnapshot(presaleSnapshotJson);
		if (snapshot == null) {
			return false;
		}
		Integer tailStart = snapshot.tailStart;
		Integer tailEnd = snapshot.tailEnd;
		if (tailStart == null || tailEnd == null) {
			return false;
		}
		return now >= tailStart && now <= tailEnd;
	}

	private boolean readDepositRefundable(String presaleSnapshotJson) {
		MapSnapshot snapshot = readSnapshot(presaleSnapshotJson);
		return snapshot != null && Boolean.TRUE.equals(snapshot.depositRefundable);
	}

	private MapSnapshot readSnapshot(String json) {
		if (json == null || json.isBlank()) {
			return null;
		}
		try {
			var root = objectMapper.readTree(json);
			MapSnapshot s = new MapSnapshot();
			s.depositRefundable = root.path("deposit_refundable").asBoolean(false);
			s.tailStart = root.path("tail_start").isNumber() ? root.path("tail_start").asInt() : null;
			s.tailEnd = root.path("tail_end").isNumber() ? root.path("tail_end").asInt() : null;
			var items = root.path("items");
			if (items.isArray()) {
				s.items = new LinkedHashMap<>();
				for (var item : items) {
					long itemId = item.path("item_id").asLong(0L);
					int qty = item.path("qty").asInt(0);
					if (itemId > 0L && qty > 0) {
						s.items.put(itemId, qty);
					}
				}
			}
			return s;
		} catch (Exception e) {
			return null;
		}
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

	private static final class MapSnapshot {
		Boolean depositRefundable;
		Integer tailStart;
		Integer tailEnd;
		Map<Long, Integer> items;
	}
}
