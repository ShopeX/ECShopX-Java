package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.mapper.OrderCheckoutSnapshotMapper;
import cn.shopex.ecshopx.orders.service.excard.NormalOrderNumericIdService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderCheckoutSnapshotService {

	private static final String LOCK_PREFIX = "checkout:snapshot:lock:";
	private static final Duration LOCK_TTL = Duration.ofSeconds(10);
	private static final int LOCK_CONTENTION_FIND_RETRIES = 3;
	private static final long LOCK_CONTENTION_RETRY_SLEEP_MS = 50L;

	private final OrderCheckoutSnapshotMapper mapper;
	private final NormalOrderNumericIdService normalOrderNumericIdService;
	private final StringRedisTemplate sharedStringRedisTemplate;

	public OrderCheckoutSnapshotService(
			OrderCheckoutSnapshotMapper mapper,
			NormalOrderNumericIdService normalOrderNumericIdService,
			@Qualifier("sharedStringRedisTemplate") StringRedisTemplate sharedStringRedisTemplate) {
		this.mapper = mapper;
		this.normalOrderNumericIdService = normalOrderNumericIdService;
		this.sharedStringRedisTemplate = sharedStringRedisTemplate;
	}

	public OrderCheckoutSnapshot createPayingSnapshot(
			long companyId,
			long userId,
			String scope,
			String payType,
			int totalFee,
			long expireAt,
			String paramsJson,
			String orderDataJson) {
		return createPayingSnapshot(
				companyId, userId, scope, payType, totalFee, expireAt, paramsJson, orderDataJson, null);
	}

	public OrderCheckoutSnapshot createPayingSnapshot(
			long companyId,
			long userId,
			String scope,
			String payType,
			int totalFee,
			long expireAt,
			String paramsJson,
			String orderDataJson,
			Long reservedOrderIdOverride) {
		if (OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN.equals(scope)
				&& reservedOrderIdOverride != null
				&& reservedOrderIdOverride > 0L) {
			return createOrReuseShopadminPayingSnapshot(
					companyId,
					userId,
					reservedOrderIdOverride,
					payType,
					totalFee,
					expireAt,
					paramsJson,
					orderDataJson);
		}
		Optional<OrderCheckoutSnapshot> active = findActive(companyId, userId, scope);
		Optional<OrderCheckoutSnapshot> paying = activePayingSnapshot(active);
		if (paying.isPresent()) {
			return paying.get();
		}
		throwIfPaidWaitOrder(active);
		return withLock(companyId, userId, scope, () -> {
			Optional<OrderCheckoutSnapshot> underLock = findActive(companyId, userId, scope);
			Optional<OrderCheckoutSnapshot> payingUnderLock = activePayingSnapshot(underLock);
			if (payingUnderLock.isPresent()) {
				return payingUnderLock.get();
			}
			throwIfPaidWaitOrder(underLock);
			return insertPayingSnapshot(
					companyId,
					userId,
					scope,
					payType,
					totalFee,
					expireAt,
					paramsJson,
					orderDataJson,
					reservedOrderIdOverride,
					userId);
		});
	}

	public Optional<OrderCheckoutSnapshot> findShopadminByReservedOrderId(long companyId, long reservedOrderId) {
		List<OrderCheckoutSnapshot> rows =
				mapper.selectList(
						new LambdaQueryWrapper<OrderCheckoutSnapshot>()
								.eq(OrderCheckoutSnapshot::getCompanyId, companyId)
								.eq(OrderCheckoutSnapshot::getReservedOrderId, reservedOrderId)
								.eq(OrderCheckoutSnapshot::getScope, OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN)
								.orderByDesc(OrderCheckoutSnapshot::getCreatedAt));
		return rows.stream().filter(row -> !isTerminalShopadminRow(row.getStatus())).findFirst();
	}

	public Optional<OrderCheckoutSnapshot> findFrontByReservedOrderId(
			long companyId, long userId, long reservedOrderId) {
		List<OrderCheckoutSnapshot> rows =
				mapper.selectList(
						new LambdaQueryWrapper<OrderCheckoutSnapshot>()
								.eq(OrderCheckoutSnapshot::getCompanyId, companyId)
								.eq(OrderCheckoutSnapshot::getUserId, userId)
								.eq(OrderCheckoutSnapshot::getReservedOrderId, reservedOrderId)
								.eq(OrderCheckoutSnapshot::getScope, OrderCheckoutSnapshotStatus.SCOPE_FRONT)
								.orderByDesc(OrderCheckoutSnapshot::getCreatedAt));
		return rows.stream()
				.filter(row -> OrderCheckoutSnapshotStatus.SCOPE_FRONT.equals(row.getScope()))
				.findFirst();
	}

	public OrderCheckoutSnapshot createOrReuseShopadminPayingSnapshot(
			long companyId,
			long userId,
			long reservedOrderId,
			String payType,
			int totalFee,
			long expireAt,
			String paramsJson,
			String orderDataJson) {
		Optional<OrderCheckoutSnapshot> existing = findShopadminByReservedOrderId(companyId, reservedOrderId);
		if (existing.isPresent()) {
			return reuseShopadminSnapshot(existing.get());
		}
		throwIfConflictingShopadminActive(companyId, userId, reservedOrderId);
		return withLock(
				companyId,
				userId,
				OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN,
				() -> {
					Optional<OrderCheckoutSnapshot> underLock =
							findShopadminByReservedOrderId(companyId, reservedOrderId);
					if (underLock.isPresent()) {
						return reuseShopadminSnapshot(underLock.get());
					}
					throwIfConflictingShopadminActive(companyId, userId, reservedOrderId);
					return insertPayingSnapshot(
							companyId,
							userId,
							OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN,
							payType,
							totalFee,
							expireAt,
							paramsJson,
							orderDataJson,
							reservedOrderId,
							userId);
				});
	}

	private OrderCheckoutSnapshot reuseShopadminSnapshot(OrderCheckoutSnapshot snap) {
		if (OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER.equals(snap.getStatus())) {
			throw new ResourceException("支付处理中，请稍后查询");
		}
		if (OrderCheckoutSnapshotStatus.PAY_FAILED_RETRYABLE.equals(snap.getStatus())
				|| OrderCheckoutSnapshotStatus.TIMED_OUT.equals(snap.getStatus())) {
			markStatus(snap.getSnapshotId(), OrderCheckoutSnapshotStatus.PAYING);
			snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		}
		return snap;
	}

	private static boolean isTerminalShopadminRow(String status) {
		if (status == null) {
			return true;
		}
		return OrderCheckoutSnapshotStatus.ORDERED.equals(status)
				|| OrderCheckoutSnapshotStatus.VOIDED.equals(status)
				|| OrderCheckoutSnapshotStatus.REFUNDED.equals(status);
	}

	private OrderCheckoutSnapshot insertPayingSnapshot(
			long companyId,
			long userId,
			String scope,
			String payType,
			int totalFee,
			long expireAt,
			String paramsJson,
			String orderDataJson,
			Long reservedOrderIdOverride,
			long idGenerationUserId) {
		long snapshotId = normalOrderNumericIdService.generate(idGenerationUserId);
		long reservedOrderId =
				reservedOrderIdOverride != null && reservedOrderIdOverride > 0L
						? reservedOrderIdOverride
						: normalOrderNumericIdService.generate(idGenerationUserId);
		OrderCheckoutSnapshot snap = new OrderCheckoutSnapshot();
		snap.setSnapshotId(snapshotId);
		snap.setCompanyId(companyId);
		snap.setUserId(userId);
		snap.setScope(scope);
		snap.setStatus(OrderCheckoutSnapshotStatus.PAYING);
		snap.setReservedOrderId(reservedOrderId);
		snap.setPayType(payType);
		snap.setTotalFee(totalFee);
		snap.setExpireAt(expireAt);
		snap.setParamsJson(paramsJson);
		snap.setOrderDataJson(orderDataJson);
		long now = Instant.now().getEpochSecond();
		snap.setCreatedAt(now);
		snap.setUpdatedAt(now);
		mapper.insert(snap);
		return snap;
	}

	public List<Long> listPayingReservedOrderIds(long companyId, long userId) {
		List<OrderCheckoutSnapshot> rows = mapper.selectList(
				new LambdaQueryWrapper<OrderCheckoutSnapshot>()
						.select(OrderCheckoutSnapshot::getReservedOrderId)
						.eq(OrderCheckoutSnapshot::getCompanyId, companyId)
						.eq(OrderCheckoutSnapshot::getUserId, userId)
						.eq(OrderCheckoutSnapshot::getStatus, OrderCheckoutSnapshotStatus.PAYING));
		List<Long> ids = new ArrayList<>();
		for (OrderCheckoutSnapshot row : rows) {
			Long reservedOrderId = row.getReservedOrderId();
			if (reservedOrderId != null && reservedOrderId > 0L && !ids.contains(reservedOrderId)) {
				ids.add(reservedOrderId);
			}
		}
		return ids;
	}

	public long findFrontPayingReservedOrderId(long companyId, long userId) {
		List<OrderCheckoutSnapshot> rows = mapper.selectList(
				new LambdaQueryWrapper<OrderCheckoutSnapshot>()
						.select(OrderCheckoutSnapshot::getReservedOrderId)
						.eq(OrderCheckoutSnapshot::getCompanyId, companyId)
						.eq(OrderCheckoutSnapshot::getUserId, userId)
						.eq(OrderCheckoutSnapshot::getScope, OrderCheckoutSnapshotStatus.SCOPE_FRONT)
						.eq(OrderCheckoutSnapshot::getStatus, OrderCheckoutSnapshotStatus.PAYING)
						.orderByDesc(OrderCheckoutSnapshot::getCreatedAt)
						.last("LIMIT 1"));
		if (rows.isEmpty() || rows.get(0).getReservedOrderId() == null) {
			return 0L;
		}
		long reservedOrderId = rows.get(0).getReservedOrderId();
		return reservedOrderId > 0L ? reservedOrderId : 0L;
	}

	public Optional<OrderCheckoutSnapshot> findActive(long companyId, long userId, String scope) {
		List<OrderCheckoutSnapshot> rows = mapper.selectList(new LambdaQueryWrapper<OrderCheckoutSnapshot>()
				.eq(OrderCheckoutSnapshot::getCompanyId, companyId)
				.eq(OrderCheckoutSnapshot::getUserId, userId)
				.eq(OrderCheckoutSnapshot::getScope, scope)
				.orderByDesc(OrderCheckoutSnapshot::getCreatedAt));
		return rows.stream()
				.filter(row -> OrderCheckoutSnapshotStatus.isActiveFrontMutex(row.getStatus()))
				.findFirst();
	}

	public void markStatus(long snapshotId, String status) {
		OrderCheckoutSnapshot patch = new OrderCheckoutSnapshot();
		patch.setSnapshotId(snapshotId);
		patch.setStatus(status);
		patch.setUpdatedAt(Instant.now().getEpochSecond());
		mapper.updateById(patch);
	}

	public void bindTradeId(long snapshotId, String tradeId) {
		OrderCheckoutSnapshot patch = new OrderCheckoutSnapshot();
		patch.setSnapshotId(snapshotId);
		patch.setTradeId(tradeId);
		patch.setUpdatedAt(Instant.now().getEpochSecond());
		mapper.updateById(patch);
	}

	public void updateOrderDataJson(long snapshotId, String orderDataJson) {
		OrderCheckoutSnapshot patch = new OrderCheckoutSnapshot();
		patch.setSnapshotId(snapshotId);
		patch.setOrderDataJson(orderDataJson);
		patch.setUpdatedAt(Instant.now().getEpochSecond());
		mapper.updateById(patch);
	}

	public void updateParamsJson(long snapshotId, String paramsJson) {
		OrderCheckoutSnapshot patch = new OrderCheckoutSnapshot();
		patch.setSnapshotId(snapshotId);
		patch.setParamsJson(paramsJson);
		patch.setUpdatedAt(Instant.now().getEpochSecond());
		mapper.updateById(patch);
	}

	public OrderCheckoutSnapshot requireBySnapshotId(long snapshotId) {
		OrderCheckoutSnapshot snap = mapper.selectById(snapshotId);
		if (snap == null) {
			throw new ResourceException("结算快照不存在");
		}
		return snap;
	}

	/** Voids other timed-out rows in the same scope so late pay on them refunds instead of re-materializing. */
	public void voidTimedOutExcept(long companyId, long userId, String scope, long keepSnapshotId) {
		List<OrderCheckoutSnapshot> rows =
				mapper.selectList(new LambdaQueryWrapper<OrderCheckoutSnapshot>()
						.eq(OrderCheckoutSnapshot::getCompanyId, companyId)
						.eq(OrderCheckoutSnapshot::getUserId, userId)
						.eq(OrderCheckoutSnapshot::getScope, scope)
						.eq(OrderCheckoutSnapshot::getStatus, OrderCheckoutSnapshotStatus.TIMED_OUT));
		for (OrderCheckoutSnapshot row : rows) {
			if (row.getSnapshotId() == null || row.getSnapshotId() == keepSnapshotId) {
				continue;
			}
			markStatus(row.getSnapshotId(), OrderCheckoutSnapshotStatus.VOIDED);
		}
	}

	private static Optional<OrderCheckoutSnapshot> activePayingSnapshot(
			Optional<OrderCheckoutSnapshot> active) {
		if (active.isPresent()
				&& OrderCheckoutSnapshotStatus.PAYING.equals(active.get().getStatus())) {
			return active;
		}
		return Optional.empty();
	}

	private OrderCheckoutSnapshot waitForConcurrentPayingSnapshot(
			long companyId, long userId, String scope) {
		for (int attempt = 0; attempt <= LOCK_CONTENTION_FIND_RETRIES; attempt++) {
			Optional<OrderCheckoutSnapshot> active = findActive(companyId, userId, scope);
			Optional<OrderCheckoutSnapshot> paying = activePayingSnapshot(active);
			if (paying.isPresent()) {
				return paying.get();
			}
			throwIfPaidWaitOrder(active);
			if (attempt < LOCK_CONTENTION_FIND_RETRIES) {
				sleepQuietly(LOCK_CONTENTION_RETRY_SLEEP_MS);
			}
		}
		throw new ResourceException("订单处理中，请稍后查询");
	}

	private static void sleepQuietly(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new ResourceException("订单处理中，请稍后查询");
		}
	}

	private void throwIfConflictingShopadminActive(long companyId, long userId, long reservedOrderId) {
		Optional<OrderCheckoutSnapshot> active = findActive(companyId, userId, OrderCheckoutSnapshotStatus.SCOPE_SHOPADMIN);
		if (active.isEmpty()) {
			return;
		}
		Long existingReserved = active.get().getReservedOrderId();
		if (existingReserved != null && existingReserved == reservedOrderId) {
			return;
		}
		throw new ResourceException("支付处理中，请稍后查询");
	}

	private static void throwIfPaidWaitOrder(Optional<OrderCheckoutSnapshot> active) {
		if (active.isPresent()
				&& OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER.equals(active.get().getStatus())) {
			throw new ResourceException("支付处理中，请稍后查询");
		}
	}

	private OrderCheckoutSnapshot withLock(
			long companyId, long userId, String scope, Supplier<OrderCheckoutSnapshot> action) {
		String lockKey = LOCK_PREFIX + companyId + ":" + userId + ":" + scope;
		String token = UUID.randomUUID().toString();
		Boolean locked;
		try {
			locked = sharedStringRedisTemplate.opsForValue().setIfAbsent(lockKey, token, LOCK_TTL);
		} catch (DataAccessException e) {
			throw new ResourceException("订单处理繁忙，请稍后查询");
		}
		if (!Boolean.TRUE.equals(locked)) {
			return waitForConcurrentPayingSnapshot(companyId, userId, scope);
		}
		try {
			return action.get();
		} finally {
			try {
				String current = sharedStringRedisTemplate.opsForValue().get(lockKey);
				if (token.equals(current)) {
					sharedStringRedisTemplate.delete(lockKey);
				}
			} catch (RuntimeException ignored) {
				// best-effort unlock
			}
		}
	}
}