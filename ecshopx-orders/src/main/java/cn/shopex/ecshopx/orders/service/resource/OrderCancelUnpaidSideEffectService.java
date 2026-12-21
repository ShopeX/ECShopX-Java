/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.orders.service.resource;

import cn.shopex.ecshopx.common.port.order.OrderCancelMarketingJoinCountPort;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPromotions;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper;
import cn.shopex.ecshopx.point.service.PointMemberMinusOrderUppointsService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 未支付取消里不能随 DB 回滚的 Redis/积分副作用：提交后再执行，失败则保持 pending 并由 leftover 幂等重试。
 */
@Service
public class OrderCancelUnpaidSideEffectService {

	private static final Logger log = LoggerFactory.getLogger(OrderCancelUnpaidSideEffectService.class);

	private final OrderCancelMarketingJoinCountPort orderCancelMarketingJoinCountPort;
	private final PointMemberMinusOrderUppointsService pointMemberMinusOrderUppointsService;
	private final OrderPromotionsMapper orderPromotionsMapper;
	private final NormalOrdersMapper normalOrdersMapper;
	private StringRedisTemplate companysRedisTemplate;

	public OrderCancelUnpaidSideEffectService(
			OrderCancelMarketingJoinCountPort orderCancelMarketingJoinCountPort,
			PointMemberMinusOrderUppointsService pointMemberMinusOrderUppointsService,
			OrderPromotionsMapper orderPromotionsMapper,
			NormalOrdersMapper normalOrdersMapper) {
		this.orderCancelMarketingJoinCountPort = orderCancelMarketingJoinCountPort;
		this.pointMemberMinusOrderUppointsService = pointMemberMinusOrderUppointsService;
		this.orderPromotionsMapper = orderPromotionsMapper;
		this.normalOrdersMapper = normalOrdersMapper;
	}

	@Autowired(required = false)
	public void setCompanysRedisTemplate(
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate) {
		this.companysRedisTemplate = companysRedisTemplate;
	}

	public void schedule(NormalOrders order, Collection<Long> activityIds) {
		schedule(order, activityIds, true);
	}

	public void scheduleJoinCount(NormalOrders order, Collection<Long> activityIds) {
		schedule(order, activityIds, false);
	}

	public void scheduleFromOrder(NormalOrders order) {
		schedule(order, loadActivityIds(order));
	}

	public void applyForLeftover(NormalOrders order) {
		if (order == null || companysRedisTemplate == null) {
			return;
		}
		ScheduledEffects scheduled = readScheduled(order);
		if (scheduled == null) {
			return;
		}
		apply(order, scheduled.activityIds, scheduled.uppoints);
	}

	public boolean hasUnfinished(NormalOrders order) {
		if (order == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return false;
		}
		if (companysRedisTemplate == null) {
			return false;
		}
		ScheduledEffects scheduled = readScheduled(order);
		if (scheduled == null) {
			return false;
		}
		if (scheduled.uppoints && needsUppoints(order) && !claimed(uppointsKey(order))) {
			return true;
		}
		for (Long activityId : scheduled.activityIds) {
			if (activityId != null && activityId > 0L && !claimed(joinCountKey(order, activityId))) {
				return true;
			}
		}
		return false;
	}

	private void schedule(NormalOrders order, Collection<Long> activityIds, boolean applyUppoints) {
		if (order == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return;
		}
		List<Long> ids = copyActivityIds(activityIds);
		boolean uppoints = applyUppoints && needsUppoints(order);
		if (ids.isEmpty() && !uppoints) {
			return;
		}
		writeScheduled(order, ids, uppoints);
		Runnable action = () -> apply(order, ids, uppoints);
		if (TransactionSynchronizationManager.isSynchronizationActive()
				&& TransactionSynchronizationManager.isActualTransactionActive()) {
			TransactionSynchronizationManager.registerSynchronization(
					new TransactionSynchronization() {
						@Override
						public void afterCommit() {
							try {
								action.run();
							} catch (RuntimeException e) {
								markPending(order);
								log.error(
										"[cancelUnpaidSideEffect] afterCommit failed, leftover will retry companyId={} orderId={}",
										order.getCompanyId(),
										order.getOrderId(),
										e);
							}
						}
					});
			return;
		}
		action.run();
	}

	private void apply(NormalOrders order, Collection<Long> activityIds, boolean applyUppoints) {
		if (applyUppoints && needsUppoints(order)) {
			applyOnce(
					uppointsKey(order),
					() -> pointMemberMinusOrderUppointsService.minusOrderUppoints(uppointData(order)));
		}
		if (orderCancelMarketingJoinCountPort == null || activityIds == null) {
			return;
		}
		for (Long activityId : activityIds) {
			if (activityId == null || activityId <= 0L || order.getUserId() == null) {
				continue;
			}
			long id = activityId;
			applyOnce(
					joinCountKey(order, id),
					() ->
							orderCancelMarketingJoinCountPort.lessJoinCount(
									order.getCompanyId(), order.getUserId(), id));
		}
	}

	private void applyOnce(String claimKey, Runnable effect) {
		if (!claim(claimKey)) {
			return;
		}
		try {
			effect.run();
		} catch (RuntimeException e) {
			releaseClaim(claimKey);
			throw e;
		}
	}

	private boolean claim(String key) {
		if (companysRedisTemplate == null || key == null) {
			return true;
		}
		Boolean claimed = companysRedisTemplate.opsForValue().setIfAbsent(key, "1");
		return Boolean.TRUE.equals(claimed);
	}

	private boolean claimed(String key) {
		if (companysRedisTemplate == null || key == null) {
			return true;
		}
		return Boolean.TRUE.equals(companysRedisTemplate.hasKey(key));
	}

	private void releaseClaim(String key) {
		if (companysRedisTemplate == null || key == null) {
			return;
		}
		companysRedisTemplate.delete(key);
	}

	private void markPending(NormalOrders order) {
		if (normalOrdersMapper == null || order.getCompanyId() == null || order.getOrderId() == null) {
			return;
		}
		normalOrdersMapper.update(
				null,
				new LambdaUpdateWrapper<NormalOrders>()
						.eq(NormalOrders::getCompanyId, order.getCompanyId())
						.eq(NormalOrders::getOrderId, order.getOrderId())
						.set(NormalOrders::getCancelResourcePending, 1));
		order.setCancelResourcePending(1);
	}

	private List<Long> loadActivityIds(NormalOrders order) {
		if (orderPromotionsMapper == null || order.getOrderId() == null) {
			return List.of();
		}
		List<OrderPromotions> promotions =
				orderPromotionsMapper.selectList(
						new LambdaQueryWrapper<OrderPromotions>().eq(OrderPromotions::getMoid, order.getOrderId()));
		if (promotions == null || promotions.isEmpty()) {
			return List.of();
		}
		Set<Long> ids = new LinkedHashSet<>();
		for (OrderPromotions promotion : promotions) {
			if (promotion == null || promotion.getActivityId() == null || promotion.getActivityId() <= 0L) {
				continue;
			}
			if ("marketing_activity".equals(promotion.getActivityType())
					|| "register_promotion".equals(promotion.getActivityType())) {
				ids.add(promotion.getActivityId());
			}
		}
		return new ArrayList<>(ids);
	}

	private static List<Long> copyActivityIds(Collection<Long> activityIds) {
		if (activityIds == null || activityIds.isEmpty()) {
			return List.of();
		}
		List<Long> ids = new ArrayList<>();
		for (Long activityId : activityIds) {
			if (activityId != null && activityId > 0L) {
				ids.add(activityId);
			}
		}
		return ids;
	}

	private static boolean needsUppoints(NormalOrders order) {
		return order.getUppointUse() != null && order.getUppointUse() > 0;
	}

	private static Map<String, Object> uppointData(NormalOrders order) {
		Map<String, Object> data = new HashMap<>();
		data.put("order_id", order.getOrderId());
		data.put("company_id", order.getCompanyId());
		data.put("user_id", order.getUserId());
		data.put("point_use", order.getPointUse() != null ? order.getPointUse() : 0);
		data.put("uppoint_use", order.getUppointUse() != null ? order.getUppointUse() : 0);
		data.put("pay_type", order.getPayType() != null ? order.getPayType() : "");
		return data;
	}

	private void writeScheduled(NormalOrders order, List<Long> activityIds, boolean uppoints) {
		if (companysRedisTemplate == null) {
			return;
		}
		StringBuilder value = new StringBuilder();
		if (uppoints) {
			value.append("uppoints");
		}
		for (Long activityId : activityIds) {
			if (value.length() > 0) {
				value.append(',');
			}
			value.append("join:").append(activityId);
		}
		companysRedisTemplate.opsForValue().set(scheduledKey(order), value.toString());
	}

	private ScheduledEffects readScheduled(NormalOrders order) {
		if (companysRedisTemplate == null) {
			return null;
		}
		String raw = companysRedisTemplate.opsForValue().get(scheduledKey(order));
		if (raw == null || raw.isBlank()) {
			return null;
		}
		boolean uppoints = false;
		List<Long> activityIds = new ArrayList<>();
		for (String part : raw.split(",")) {
			if (part == null || part.isBlank()) {
				continue;
			}
			if ("uppoints".equals(part)) {
				uppoints = true;
				continue;
			}
			if (part.startsWith("join:")) {
				try {
					activityIds.add(Long.parseLong(part.substring(5)));
				} catch (NumberFormatException ignored) {
					// skip malformed activity id
				}
			}
		}
		if (!uppoints && activityIds.isEmpty()) {
			return null;
		}
		return new ScheduledEffects(activityIds, uppoints);
	}

	private static String joinCountKey(NormalOrders order, long activityId) {
		return "orderCancelJoinCount:" + order.getCompanyId() + ":" + order.getOrderId() + ":" + activityId;
	}

	private static String uppointsKey(NormalOrders order) {
		return "orderCancelUppoints:" + order.getCompanyId() + ":" + order.getOrderId();
	}

	private static String scheduledKey(NormalOrders order) {
		return "orderCancelUnpaidScheduled:" + order.getCompanyId() + ":" + order.getOrderId();
	}

	private static final class ScheduledEffects {
		private final List<Long> activityIds;
		private final boolean uppoints;

		private ScheduledEffects(List<Long> activityIds, boolean uppoints) {
			this.activityIds = activityIds;
			this.uppoints = uppoints;
		}
	}
}
