package cn.shopex.ecshopx.orders.service.checkout;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.orders.domain.OrderCheckoutSnapshot;
import cn.shopex.ecshopx.orders.mapper.OrderCheckoutSnapshotMapper;
import cn.shopex.ecshopx.orders.service.excard.NormalOrderNumericIdService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.Duration;
import java.time.Instant;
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
		Optional<OrderCheckoutSnapshot> active = findActive(companyId, userId, scope);
		if (active.isPresent()
				&& OrderCheckoutSnapshotStatus.PAYING.equals(active.get().getStatus())) {
			return active.get();
		}
		if (active.isPresent()
				&& OrderCheckoutSnapshotStatus.PAID_WAIT_ORDER.equals(active.get().getStatus())) {
			throw new ResourceException("支付处理中，请稍后查询");
		}
		return withLock(companyId, userId, scope, () -> {
			long snapshotId = normalOrderNumericIdService.generate(userId);
			long reservedOrderId = normalOrderNumericIdService.generate(userId);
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
		});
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

	public OrderCheckoutSnapshot requireByTradeId(String tradeId) {
		OrderCheckoutSnapshot snap = mapper.selectOne(new LambdaQueryWrapper<OrderCheckoutSnapshot>()
				.eq(OrderCheckoutSnapshot::getTradeId, tradeId)
				.last("LIMIT 1"));
		if (snap == null) {
			throw new ResourceException("支付单不存在");
		}
		return snap;
	}

	private <T> T withLock(long companyId, long userId, String scope, Supplier<T> action) {
		String lockKey = LOCK_PREFIX + companyId + ":" + userId + ":" + scope;
		String token = UUID.randomUUID().toString();
		Boolean locked;
		try {
			locked = sharedStringRedisTemplate.opsForValue().setIfAbsent(lockKey, token, LOCK_TTL);
		} catch (DataAccessException e) {
			throw new ResourceException("订单处理繁忙，请稍后查询");
		}
		if (!Boolean.TRUE.equals(locked)) {
			throw new ResourceException("订单处理中，请稍后查询");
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