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

package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.goods.domain.GoodsPresaleLimitReservation;
import cn.shopex.ecshopx.goods.mapper.GoodsPresaleLimitReservationMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 预售限购占坑读写（ECX-11608）。 */
@Service
public class GoodsPresaleLimitReservationService {

	private final GoodsPresaleLimitReservationMapper mapper;

	public GoodsPresaleLimitReservationService(GoodsPresaleLimitReservationMapper mapper) {
		this.mapper = mapper;
	}

	public long sumActiveQty(long companyId, long userId, long goodsId) {
		return mapper.sumActiveQty(companyId, userId, goodsId);
	}

	public void ensureWithinLimit(long companyId, long userId, long goodsId, int limitNum, int requestedQty) {
		withUserGoodsLock(
				companyId,
				userId,
				goodsId,
				() -> {
					long used = mapper.sumActiveQty(companyId, userId, goodsId);
					int remain = limitNum - (int) used;
					if (requestedQty > remain) {
						throw new ResourceException("超过限购数量，剩余可购 " + Math.max(remain, 0));
					}
				});
	}

	@Transactional(rollbackFor = Exception.class)
	public void reserve(long companyId, long userId, long goodsId, long orderId, int qty) {
		if (qty < 1 || orderId <= 0) {
			return;
		}
		withUserGoodsLock(companyId, userId, goodsId, () -> {
			GoodsPresaleLimitReservation existing =
					mapper.selectOne(
							new LambdaQueryWrapper<GoodsPresaleLimitReservation>()
									.eq(GoodsPresaleLimitReservation::getCompanyId, companyId)
									.eq(GoodsPresaleLimitReservation::getOrderId, orderId)
									.last("LIMIT 1"));
			if (existing != null) {
				return;
			}
			int now = (int) Instant.now().getEpochSecond();
			GoodsPresaleLimitReservation row = new GoodsPresaleLimitReservation();
			row.setCompanyId(companyId);
			row.setUserId(userId);
			row.setGoodsId(goodsId);
			row.setOrderId(orderId);
			row.setQty(qty);
			row.setStatus(GoodsPresaleLimitReservation.STATUS_RESERVED);
			row.setCreated(now);
			row.setUpdated(now);
			mapper.insert(row);
		});
	}

	@Transactional(rollbackFor = Exception.class)
	public void consume(long companyId, long orderId) {
		if (orderId <= 0) {
			return;
		}
		int now = (int) Instant.now().getEpochSecond();
		mapper.update(
				null,
				new LambdaUpdateWrapper<GoodsPresaleLimitReservation>()
						.eq(GoodsPresaleLimitReservation::getCompanyId, companyId)
						.eq(GoodsPresaleLimitReservation::getOrderId, orderId)
						.eq(GoodsPresaleLimitReservation::getStatus, GoodsPresaleLimitReservation.STATUS_RESERVED)
						.set(GoodsPresaleLimitReservation::getStatus, GoodsPresaleLimitReservation.STATUS_CONSUMED)
						.set(GoodsPresaleLimitReservation::getUpdated, now));
	}

	public boolean hasUnreleased(long companyId, long orderId) {
		return unreleasedQty(companyId, orderId) > 0;
	}

	public int unreleasedQty(long companyId, long orderId) {
		if (companyId <= 0L || orderId <= 0L) {
			return 0;
		}
		GoodsPresaleLimitReservation row =
				mapper.selectOne(
						new LambdaQueryWrapper<GoodsPresaleLimitReservation>()
								.eq(GoodsPresaleLimitReservation::getCompanyId, companyId)
								.eq(GoodsPresaleLimitReservation::getOrderId, orderId)
								.last("LIMIT 1"));
		if (row == null || row.getQty() == null || row.getQty() <= 0) {
			return 0;
		}
		String status = row.getStatus() == null ? "" : row.getStatus();
		if (GoodsPresaleLimitReservation.STATUS_RESERVED.equals(status)
				|| GoodsPresaleLimitReservation.STATUS_CONSUMED.equals(status)) {
			return row.getQty();
		}
		return 0;
	}

	@Transactional(rollbackFor = Exception.class)
	public void releaseToRemainingQty(long companyId, long orderId, int remainingQty) {
		if (orderId <= 0L) {
			return;
		}
		if (remainingQty <= 0) {
			release(companyId, orderId);
			return;
		}
		GoodsPresaleLimitReservation row =
				mapper.selectOne(
						new LambdaQueryWrapper<GoodsPresaleLimitReservation>()
								.eq(GoodsPresaleLimitReservation::getCompanyId, companyId)
								.eq(GoodsPresaleLimitReservation::getOrderId, orderId)
								.last("LIMIT 1"));
		if (row == null || row.getQty() == null) {
			return;
		}
		String status = row.getStatus() == null ? "" : row.getStatus();
		if (!GoodsPresaleLimitReservation.STATUS_RESERVED.equals(status)
				&& !GoodsPresaleLimitReservation.STATUS_CONSUMED.equals(status)) {
			return;
		}
		if (row.getQty() <= remainingQty) {
			return;
		}
		int now = (int) Instant.now().getEpochSecond();
		mapper.update(
				null,
				new LambdaUpdateWrapper<GoodsPresaleLimitReservation>()
						.eq(GoodsPresaleLimitReservation::getCompanyId, companyId)
						.eq(GoodsPresaleLimitReservation::getOrderId, orderId)
						.in(
								GoodsPresaleLimitReservation::getStatus,
								GoodsPresaleLimitReservation.STATUS_RESERVED,
								GoodsPresaleLimitReservation.STATUS_CONSUMED)
						.set(GoodsPresaleLimitReservation::getQty, remainingQty)
						.set(GoodsPresaleLimitReservation::getUpdated, now));
	}

	@Transactional(rollbackFor = Exception.class)
	public void release(long companyId, long orderId) {
		if (orderId <= 0) {
			return;
		}
		int now = (int) Instant.now().getEpochSecond();
		mapper.update(
				null,
				new LambdaUpdateWrapper<GoodsPresaleLimitReservation>()
						.eq(GoodsPresaleLimitReservation::getCompanyId, companyId)
						.eq(GoodsPresaleLimitReservation::getOrderId, orderId)
						.in(
								GoodsPresaleLimitReservation::getStatus,
								GoodsPresaleLimitReservation.STATUS_RESERVED,
								GoodsPresaleLimitReservation.STATUS_CONSUMED)
						.set(GoodsPresaleLimitReservation::getStatus, GoodsPresaleLimitReservation.STATUS_RELEASED)
						.set(GoodsPresaleLimitReservation::getUpdated, now));
	}

	private void withUserGoodsLock(long companyId, long userId, long goodsId, Runnable action) {
		String lockName = "presale_limit:" + companyId + ":" + userId + ":" + goodsId;
		Integer got = mapper.acquireNamedLock(lockName, 10);
		if (got == null || got != 1) {
			throw new ResourceException("预售限购校验繁忙，请重试");
		}
		try {
			action.run();
		} finally {
			mapper.releaseNamedLock(lockName);
		}
	}
}