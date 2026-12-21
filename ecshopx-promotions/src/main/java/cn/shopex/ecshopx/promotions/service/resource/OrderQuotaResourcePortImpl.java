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
import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.promotions.service.LimitPersonBuyService;
import cn.shopex.ecshopx.promotions.service.SeckillUserBuysStoreService;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

	public OrderQuotaResourcePortImpl(
			LimitPersonBuyService limitPersonBuyService,
			SeckillUserBuysStoreService seckillUserBuysStoreService) {
		this.limitPersonBuyService = limitPersonBuyService;
		this.seckillUserBuysStoreService = seckillUserBuysStoreService;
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
	@Transactional(rollbackFor = Exception.class)
	public void releaseQuota(long companyId, long userId, long orderId, List<OrderResourceLine> lines) {
		if (orderId <= 0L || CollectionUtils.isEmpty(lines)) {
			return;
		}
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