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

package cn.shopex.ecshopx.promotions.service.resource;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.PresaleLimitReservationPort;
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.orders.domain.NormalOrdersItems;
import cn.shopex.ecshopx.orders.domain.OrderPromotions;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPromotionsMapper;
import cn.shopex.ecshopx.promotions.service.LimitPersonBuyService;
import cn.shopex.ecshopx.promotions.service.SeckillUserBuysStoreService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.CollectionUtils;

/**
 * 限购 / 限时特惠额度端口。
 *
 * <p>与 {@link cn.shopex.ecshopx.common.resource.OrderStockResourcePort} 共用 {@link OrderResourceLine}
 * 列表时：仅 {@code poolType=LIMIT}（{@code supplierId=limit_id}）与 {@code poolType=SECKILL_QUOTA}
 * 或非标库存池的 {@code orderClass=seckill} 行会占额度；库存池类型行跳过。
 *
 * <p>秒杀金额：Task 6 工厂须在秒杀额度行的 {@code storePoolNum} 写入 {@code activityPriceFen * qty}。
 */
@Service
public class OrderQuotaResourcePortImpl implements OrderQuotaResourcePort {

	private static final Logger log = LoggerFactory.getLogger(OrderQuotaResourcePortImpl.class);

	private static final Set<String> STOCK_POOL_TYPES =
			Set.of(
					"PLATFORM",
					"DISTRIBUTOR",
					"SUPPLIER",
					"DUAL",
					"MERGED",
					"POINTSMALL",
					"SECKILL",
					"GROUP");

	private final LimitPersonBuyService limitPersonBuyService;
	private final SeckillUserBuysStoreService seckillUserBuysStoreService;
	private final NormalOrdersItemsMapper normalOrdersItemsMapper;
	private final OrderPromotionsMapper orderPromotionsMapper;
	private final PresaleLimitReservationPort presaleLimitReservationPort;

	public OrderQuotaResourcePortImpl(
			LimitPersonBuyService limitPersonBuyService,
			SeckillUserBuysStoreService seckillUserBuysStoreService) {
		this(
				limitPersonBuyService,
				seckillUserBuysStoreService,
				null,
				null,
				(PresaleLimitReservationPort) null);
	}

	public OrderQuotaResourcePortImpl(
			LimitPersonBuyService limitPersonBuyService,
			SeckillUserBuysStoreService seckillUserBuysStoreService,
			NormalOrdersItemsMapper normalOrdersItemsMapper) {
		this(
				limitPersonBuyService,
				seckillUserBuysStoreService,
				normalOrdersItemsMapper,
				null,
				(PresaleLimitReservationPort) null);
	}

	public OrderQuotaResourcePortImpl(
			LimitPersonBuyService limitPersonBuyService,
			SeckillUserBuysStoreService seckillUserBuysStoreService,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderPromotionsMapper orderPromotionsMapper,
			PresaleLimitReservationPort presaleLimitReservationPort) {
		this.limitPersonBuyService = limitPersonBuyService;
		this.seckillUserBuysStoreService = seckillUserBuysStoreService;
		this.normalOrdersItemsMapper = normalOrdersItemsMapper;
		this.orderPromotionsMapper = orderPromotionsMapper;
		this.presaleLimitReservationPort = presaleLimitReservationPort;
	}

	@org.springframework.beans.factory.annotation.Autowired
	public OrderQuotaResourcePortImpl(
			LimitPersonBuyService limitPersonBuyService,
			SeckillUserBuysStoreService seckillUserBuysStoreService,
			NormalOrdersItemsMapper normalOrdersItemsMapper,
			OrderPromotionsMapper orderPromotionsMapper,
			org.springframework.beans.factory.ObjectProvider<PresaleLimitReservationPort>
					presaleLimitReservationPort) {
		this(
				limitPersonBuyService,
				seckillUserBuysStoreService,
				normalOrdersItemsMapper,
				orderPromotionsMapper,
				presaleLimitReservationPort == null
						? null
						: presaleLimitReservationPort.getIfAvailable());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void reserveQuota(long companyId, long userId, long orderId, List<OrderResourceLine> lines) {
		if (CollectionUtils.isEmpty(lines) || orderId <= 0L) {
			return;
		}
		for (OrderResourceLine line : lines) {
			if (line == null || line.getQty() <= 0) {
				continue;
			}
			String pool = upperPool(line);
			if ("LIMIT".equals(pool)) {
				requireLimitLineIds(line);
				limitPersonBuyService.reserveForOrder(
						companyId,
						userId,
						orderId,
						line.getSupplierId(),
						line.getItemId(),
						line.getDistributorId(),
						line.getQty());
			} else if (requiresSeckillQuota(line)) {
				requireSeckillLineIds(line);
				long priceFen = Math.max(0, line.getStorePoolNum());
				seckillUserBuysStoreService.reserveUserBuys(
						line.getSupplierId(), companyId, userId, line.getItemId(), line.getQty(), priceFen);
			}
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void confirmQuota(long companyId, long orderId) {
		if (orderId <= 0L) {
			return;
		}
		limitPersonBuyService.confirmForOrder(companyId, orderId);
		seckillUserBuysStoreService.confirmUserBuys(companyId, orderId);
	}

	@Override
	public boolean hasUnconfirmedQuota(long companyId, long orderId) {
		return limitPersonBuyService.hasReservedForOrder(companyId, orderId);
	}

	@Override
	public boolean hasUnreleasedQuota(long companyId, long orderId) {
		return limitPersonBuyService.hasUnreleasedForOrder(companyId, orderId);
	}

	@Override
	public int unreleasedLimitQty(
			long companyId, long orderId, long limitId, long itemId, long distributorId) {
		return limitPersonBuyService.unreleasedNumberForOrder(
				companyId, orderId, limitId, itemId, distributorId);
	}

	@Override
	public boolean hasUnreleasedSeckillQuota(long companyId, long orderId) {
		if (normalOrdersItemsMapper == null || companyId <= 0L || orderId <= 0L) {
			return false;
		}
		List<NormalOrdersItems> items =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>()
								.eq(NormalOrdersItems::getCompanyId, companyId)
								.eq(NormalOrdersItems::getOrderId, orderId));
		if (items == null || items.isEmpty()) {
			return false;
		}
		Map<Long, Long> activityByItemId = seckillActivityIdByItemId(orderId);
		for (NormalOrdersItems item : items) {
			if (item == null || item.getItemId() == null || item.getItemId() <= 0L) {
				continue;
			}
			long seckillId = activityByItemId.getOrDefault(item.getItemId(), 0L);
			if (seckillId <= 0L) {
				seckillId = item.getActId() == null ? 0L : item.getActId();
			}
			int cancelQty = item.getCancelItemNum() == null ? 0 : Math.max(0, item.getCancelItemNum());
			if (seckillId <= 0L || cancelQty <= 0) {
				continue;
			}
			int released =
					seckillUserBuysStoreService.releasedOrderQty(
							companyId, orderId, seckillId, item.getItemId());
			if (released < cancelQty) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean hasUnreleasedPresaleLimit(long companyId, long orderId) {
		return unreleasedPresaleLimitQty(companyId, orderId) > 0;
	}

	@Override
	public int unreleasedPresaleLimitQty(long companyId, long orderId) {
		return presaleLimitReservationPort == null
				? 0
				: Math.max(0, presaleLimitReservationPort.unreleasedQty(companyId, orderId));
	}

	private Map<Long, Long> seckillActivityIdByItemId(long orderId) {
		Map<Long, Long> activityByItemId = new LinkedHashMap<>();
		if (orderPromotionsMapper == null || orderId <= 0L) {
			return activityByItemId;
		}
		List<OrderPromotions> promotions =
				orderPromotionsMapper.selectList(
						new LambdaQueryWrapper<OrderPromotions>()
								.eq(OrderPromotions::getMoid, orderId)
								.eq(OrderPromotions::getActivityType, "limited_time_sale"));
		if (promotions == null) {
			return activityByItemId;
		}
		for (OrderPromotions promo : promotions) {
			if (promo == null || promo.getItemId() == null || promo.getItemId() <= 0L) {
				continue;
			}
			long activityId = promo.getActivityId() == null ? 0L : promo.getActivityId();
			if (activityId > 0L) {
				activityByItemId.putIfAbsent(promo.getItemId(), activityId);
			}
		}
		return activityByItemId;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void releaseQuota(long companyId, long userId, long orderId, List<OrderResourceLine> lines) {
		if (orderId <= 0L) {
			return;
		}
		List<OrderResourceLine> seckillLines = new ArrayList<>();
		if (!CollectionUtils.isEmpty(lines)) {
			for (OrderResourceLine line : lines) {
				if (line == null || line.getQty() <= 0) {
					continue;
				}
				String pool = upperPool(line);
				if ("LIMIT".equals(pool)) {
					requireLimitLineIds(line);
					limitPersonBuyService.releaseForOrder(
							companyId,
							userId,
							orderId,
							line.getSupplierId(),
							line.getItemId(),
							line.getDistributorId(),
							line.getQty());
				} else if (requiresSeckillQuota(line)) {
					requireSeckillLineIds(line);
					seckillLines.add(line);
				}
			}
		}
		if (presaleLimitReservationPort != null) {
			int remaining = remainingPresaleLimitQty(companyId, orderId);
			if (remaining <= 0) {
				presaleLimitReservationPort.release(companyId, orderId);
			} else {
				presaleLimitReservationPort.releaseToRemainingQty(companyId, orderId, remaining);
			}
		}
		releaseSeckillQuotaAfterCommit(companyId, userId, orderId, seckillLines);
	}

	private void releaseSeckillQuotaAfterCommit(
			long companyId, long userId, long orderId, List<OrderResourceLine> seckillLines) {
		if (seckillLines == null || seckillLines.isEmpty()) {
			return;
		}
		Runnable release = () -> releaseSeckillQuotaNow(companyId, userId, orderId, seckillLines);
		if (TransactionSynchronizationManager.isSynchronizationActive()
				&& TransactionSynchronizationManager.isActualTransactionActive()) {
			TransactionSynchronizationManager.registerSynchronization(
					new TransactionSynchronization() {
						@Override
						public void afterCommit() {
							try {
								release.run();
							} catch (RuntimeException e) {
								log.error(
										"[quotaRelease] seckill Redis release failed after cancel commit, leftover will retry companyId={} orderId={}",
										companyId,
										orderId,
										e);
							}
						}
					});
			return;
		}
		release.run();
	}

	private void releaseSeckillQuotaNow(
			long companyId, long userId, long orderId, List<OrderResourceLine> seckillLines) {
		for (OrderResourceLine line : seckillLines) {
			long priceFen = Math.max(0, line.getStorePoolNum());
			seckillUserBuysStoreService.releaseUserBuys(
					line.getSupplierId(),
					companyId,
					userId,
					orderId,
					line.getItemId(),
					line.getQty(),
					priceFen);
		}
	}

	private int remainingPresaleLimitQty(long companyId, long orderId) {
		if (normalOrdersItemsMapper == null || companyId <= 0L || orderId <= 0L) {
			return 0;
		}
		List<NormalOrdersItems> items =
				normalOrdersItemsMapper.selectList(
						new LambdaQueryWrapper<NormalOrdersItems>()
								.eq(NormalOrdersItems::getCompanyId, companyId)
								.eq(NormalOrdersItems::getOrderId, orderId));
		if (items == null || items.isEmpty()) {
			return 0;
		}
		int remaining = 0;
		for (NormalOrdersItems item : items) {
			if (item == null) {
				continue;
			}
			int num = item.getNum() == null ? 0 : Math.max(0, item.getNum());
			int cancelled = item.getCancelItemNum() == null ? 0 : Math.max(0, item.getCancelItemNum());
			remaining += Math.max(0, num - cancelled);
		}
		return remaining;
	}

	private static void requireLimitLineIds(OrderResourceLine line) {
		if (line.getSupplierId() <= 0L || line.getItemId() <= 0L) {
			throw new ResourceException("限购参数无效");
		}
	}

	private static void requireSeckillLineIds(OrderResourceLine line) {
		if (line.getSupplierId() <= 0L || line.getItemId() <= 0L) {
			throw new ResourceException("限时特惠参数无效");
		}
	}

	private static boolean requiresSeckillQuota(OrderResourceLine line) {
		String pool = upperPool(line);
		if ("SECKILL_QUOTA".equals(pool)) {
			return true;
		}
		return "seckill".equalsIgnoreCase(line.getOrderClass()) && !STOCK_POOL_TYPES.contains(pool);
	}

	private static String upperPool(OrderResourceLine line) {
		return line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
	}
}