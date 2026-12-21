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

package cn.shopex.ecshopx.point.service.resource;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.resource.OrderPointResourcePort;
import cn.shopex.ecshopx.point.domain.PointMember;
import cn.shopex.ecshopx.point.mapper.PointMemberMapper;
import cn.shopex.ecshopx.point.service.PointMemberAddPointService;
import cn.shopex.ecshopx.point.service.PointMemberCancelOrderReturnPointsService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderPointResourcePortImpl implements OrderPointResourcePort {

	private final PointMemberMapper pointMemberMapper;
	private final PointMemberCancelOrderReturnPointsService pointMemberCancelOrderReturnPointsService;

	public OrderPointResourcePortImpl(
			PointMemberMapper pointMemberMapper,
			PointMemberCancelOrderReturnPointsService pointMemberCancelOrderReturnPointsService) {
		this.pointMemberMapper = pointMemberMapper;
		this.pointMemberCancelOrderReturnPointsService = pointMemberCancelOrderReturnPointsService;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void freezePoint(long companyId, long userId, long orderId, int point) {
		if (point <= 0) {
			return;
		}
		PointMember row = loadMember(companyId, userId);
		long pointBal = pointOf(row);
		long frozenBal = frozenOf(row);
		if (pointBal - frozenBal < point) {
			throw new ResourceException("积分不足");
		}
		assertUpdated(pointMemberMapper.update(
				null,
				new LambdaUpdateWrapper<PointMember>()
						.eq(PointMember::getUserId, userId)
						.eq(PointMember::getCompanyId, companyId)
						.apply("point - frozen_point >= {0}", point)
						.setSql("frozen_point = frozen_point + " + point)));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void confirmPoint(long companyId, long userId, long orderId, int point) {
		if (point <= 0) {
			return;
		}
		PointMember row = loadMember(companyId, userId);
		long pointBal = pointOf(row);
		long frozenBal = frozenOf(row);
		if (frozenBal < point) {
			throw new ResourceException("积分不足");
		}
		if (pointBal < point) {
			throw new ResourceException("积分不足");
		}
		assertUpdated(pointMemberMapper.update(
				null,
				new LambdaUpdateWrapper<PointMember>()
						.eq(PointMember::getUserId, userId)
						.eq(PointMember::getCompanyId, companyId)
						.apply("frozen_point >= {0}", point)
						.apply("point >= {0}", point)
						.setSql("point = point - " + point + ", frozen_point = frozen_point - " + point)));
		int remainingPoint = (int) Math.min(pointBal - point, Integer.MAX_VALUE);
		PointMemberAddPointService.insertOrderPointDeductionLog(
				pointMemberMapper, userId, companyId, point, orderId, remainingPoint, "订单抵扣积分");
	}

	@Override
	public boolean hasUnconfirmedPoint(long companyId, long userId, long orderId, int point) {
		if (point <= 0) {
			return false;
		}
		return pointMemberMapper.countOrderPointDeductionLog(userId, companyId, 12, String.valueOf(orderId))
				<= 0;
	}

	@Override
	public boolean hasUnreleasedPoint(
			long companyId, long userId, long orderId, int point, boolean alreadyConfirmed) {
		if (point <= 0) {
			return false;
		}
		if (alreadyConfirmed) {
			int deducted =
					pointMemberMapper.countOrderPointDeductionLog(userId, companyId, 12, String.valueOf(orderId));
			int returned =
					pointMemberMapper.countOrderPointDeductionLog(userId, companyId, 9, String.valueOf(orderId));
			return deducted > 0 && returned <= 0;
		}
		try {
			return frozenOf(loadMember(companyId, userId)) >= point;
		} catch (RuntimeException e) {
			return false;
		}
	}

	@Override
	public boolean hasUnreleasedPoint(
			long companyId,
			long userId,
			long orderId,
			int point,
			boolean alreadyConfirmed,
			int explainedFrozenByOtherOpenOrders) {
		if (alreadyConfirmed) {
			return hasUnreleasedPoint(companyId, userId, orderId, point, true);
		}
		if (point <= 0) {
			return false;
		}
		try {
			long surplus =
					frozenOf(loadMember(companyId, userId)) - Math.max(0, explainedFrozenByOtherOpenOrders);
			return surplus >= point;
		} catch (RuntimeException e) {
			return false;
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void releasePoint(long companyId, long userId, long orderId, int point, boolean alreadyConfirmed) {
		if (point <= 0) {
			return;
		}
		if (alreadyConfirmed) {
			pointMemberCancelOrderReturnPointsService.cancelOrderReturnBackPoints(
					userId, companyId, point, orderId);
			return;
		}
		PointMember row = loadMember(companyId, userId);
		if (frozenOf(row) < point) {
			throw new ResourceException("积分不足");
		}
		assertUpdated(pointMemberMapper.update(
				null,
				new LambdaUpdateWrapper<PointMember>()
						.eq(PointMember::getUserId, userId)
						.eq(PointMember::getCompanyId, companyId)
						.apply("frozen_point >= {0}", point)
						.setSql("frozen_point = frozen_point - " + point)));
	}

	private PointMember loadMember(long companyId, long userId) {
		PointMember row =
				pointMemberMapper.selectOne(
						new LambdaQueryWrapper<PointMember>()
								.eq(PointMember::getUserId, userId)
								.eq(PointMember::getCompanyId, companyId)
								.last("LIMIT 1"));
		if (row == null) {
			throw new ResourceException("积分不足");
		}
		return row;
	}

	private static long pointOf(PointMember row) {
		return row.getPoint() == null ? 0L : row.getPoint();
	}

	private static long frozenOf(PointMember row) {
		return row.getFrozenPoint() == null ? 0L : row.getFrozenPoint();
	}

	private static void assertUpdated(int rows) {
		if (rows < 1) {
			throw new ResourceException("积分不足");
		}
	}
}