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

import cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort;
import cn.shopex.ecshopx.common.resource.OrderResourceLine;
import cn.shopex.ecshopx.promotions.service.LimitPersonBuyService;
import cn.shopex.ecshopx.promotions.service.SeckillUserBuysStoreService;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Service
public class OrderQuotaResourcePortImpl implements OrderQuotaResourcePort {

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
			if (isLimitedBuyLine(line)) {
				long limitId = resolveLimitId(line);
				limitPersonBuyService.reserveForOrder(
						companyId,
						userId,
						orderId,
						limitId,
						line.getItemId(),
						line.getDistributorId(),
						line.getQty(),
						line.getStorePoolNum());
			} else if (isLimitedTimeSaleLine(line)) {
				long seckillId = line.getSupplierId();
				long priceFen = Math.max(0, line.getStorePoolNum());
				seckillUserBuysStoreService.reserveUserBuys(
						seckillId, companyId, userId, line.getItemId(), line.getQty(), priceFen);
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
	@Transactional(rollbackFor = Exception.class)
	public void releaseQuota(long companyId, long userId, long orderId, List<OrderResourceLine> lines) {
		if (orderId <= 0L || CollectionUtils.isEmpty(lines)) {
			return;
		}
		for (OrderResourceLine line : lines) {
			if (line == null || line.getQty() <= 0) {
				continue;
			}
			if (isLimitedBuyLine(line)) {
				long limitId = resolveLimitId(line);
				limitPersonBuyService.releaseForOrder(
						companyId,
						userId,
						orderId,
						limitId,
						line.getItemId(),
						line.getDistributorId(),
						line.getQty());
			} else if (isLimitedTimeSaleLine(line)) {
				long seckillId = line.getSupplierId();
				long priceFen = Math.max(0, line.getStorePoolNum());
				seckillUserBuysStoreService.releaseUserBuys(
						seckillId, companyId, userId, line.getItemId(), line.getQty(), priceFen);
			}
		}
	}

	private static boolean isLimitedBuyLine(OrderResourceLine line) {
		String pool = line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
		if ("LIMIT".equals(pool)) {
			return true;
		}
		return "PLATFORM".equals(pool)
				&& "normal".equalsIgnoreCase(line.getOrderClass())
				&& !line.isPresale()
				&& !line.isGift();
	}

	private static boolean isLimitedTimeSaleLine(OrderResourceLine line) {
		if ("seckill".equalsIgnoreCase(line.getOrderClass())) {
			return true;
		}
		String pool = line.getPoolType() == null ? "" : line.getPoolType().trim().toUpperCase(Locale.ROOT);
		return "SECKILL_QUOTA".equals(pool);
	}

	/** supplierId 为活动 ID；PLATFORM 限购行未带 supplierId 时用 orderItemId 传递 limit_id（工厂约定）。 */
	private static long resolveLimitId(OrderResourceLine line) {
		if (line.getSupplierId() > 0L) {
			return line.getSupplierId();
		}
		return line.getOrderItemId();
	}
}