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

package cn.shopex.ecshopx.kaquan.service.resource;

import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.common.port.order.OrderCancelUserDiscountRestorePort;
import cn.shopex.ecshopx.common.resource.OrderCouponResourcePort;
import cn.shopex.ecshopx.kaquan.domain.UserDiscount;
import cn.shopex.ecshopx.kaquan.mapper.UserDiscountMapper;
import cn.shopex.ecshopx.kaquan.service.discount.UserDiscountConsumCardService;
import cn.shopex.ecshopx.thirdparty.service.dmcrm.DmCrmSettingReadPort;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Service
public class OrderCouponResourcePortImpl implements OrderCouponResourcePort {

	private static final String CONSUME_OUTER_ORDER = "下单";
	private static final List<Integer> UNUSED_STATUSES = List.of(1, 4);

	private final UserDiscountMapper userDiscountMapper;
	private final UserDiscountConsumCardService userDiscountConsumCardService;
	private final OrderCancelUserDiscountRestorePort orderCancelUserDiscountRestorePort;
	private final DmCrmSettingReadPort dmCrmSettingReadPort;

	private long lastLockOrderId;
	private int lastStatus;

	public OrderCouponResourcePortImpl(
			UserDiscountMapper userDiscountMapper,
			UserDiscountConsumCardService userDiscountConsumCardService,
			OrderCancelUserDiscountRestorePort orderCancelUserDiscountRestorePort,
			DmCrmSettingReadPort dmCrmSettingReadPort) {
		this.userDiscountMapper = userDiscountMapper;
		this.userDiscountConsumCardService = userDiscountConsumCardService;
		this.orderCancelUserDiscountRestorePort = orderCancelUserDiscountRestorePort;
		this.dmCrmSettingReadPort = dmCrmSettingReadPort;
	}

	long lastLockOrderId() {
		return lastLockOrderId;
	}

	int lastStatus() {
		return lastStatus;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void freezeCoupon(long companyId, long userId, long orderId, List<String> codes) {
		if (CollectionUtils.isEmpty(codes)) {
			return;
		}
		for (String rawCode : codes) {
			if (!StringUtils.hasText(rawCode)) {
				continue;
			}
			String code = rawCode.trim();
			UserDiscount row = loadUserCoupon(companyId, userId, code);
			if (row == null) {
				throw new ResourceException("优惠券不可用");
			}
			long existingLock = lockOrderIdOf(row);
			if (existingLock == orderId && isUnusedStatus(row.getStatus())) {
				lastLockOrderId = orderId;
				lastStatus = row.getStatus();
				continue;
			}
			if (existingLock != 0L && existingLock != orderId) {
				throw new ResourceException("优惠券不可用");
			}
			if (!isUnusedStatus(row.getStatus())) {
				throw new ResourceException("优惠券不可用");
			}
			assertUpdated(userDiscountMapper.update(
					null,
					new LambdaUpdateWrapper<UserDiscount>()
							.eq(UserDiscount::getId, row.getId())
							.eq(UserDiscount::getCompanyId, companyId)
							.eq(UserDiscount::getUserId, userId)
							.in(UserDiscount::getStatus, UNUSED_STATUSES)
							.eq(UserDiscount::getLockOrderId, 0L)
							.set(UserDiscount::getLockOrderId, orderId)));
			lastLockOrderId = orderId;
			lastStatus = row.getStatus();
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void confirmCoupon(long companyId, long userId, long orderId) {
		for (UserDiscount row : lockedCouponsForOrder(companyId, userId, orderId)) {
			if (row.getStatus() != null && row.getStatus() == 2) {
				continue;
			}
			if (userDiscountConsumCardService != null) {
				userDiscountConsumCardService.consumeCouponForShopadminOrderCreate(
						companyId, userId, row.getCode(), CONSUME_OUTER_ORDER, String.valueOf(orderId), "");
				lastStatus = 2;
				continue;
			}
			confirmLockedViaMapper(companyId, userId, orderId, row);
		}
	}

	@Override
	public boolean hasUnconfirmedCoupon(long companyId, long userId, long orderId) {
		for (UserDiscount row : lockedCouponsForOrder(companyId, userId, orderId)) {
			if (row != null && isUnusedStatus(row.getStatus()) && lockOrderIdOf(row) == orderId) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean hasUnreleasedCoupon(
			long companyId, long userId, long orderId, boolean alreadyConfirmed) {
		if (!alreadyConfirmed) {
			return hasUnconfirmedCoupon(companyId, userId, orderId);
		}
		for (UserDiscount row : consumedCouponsForOrder(companyId, userId, orderId)) {
			if (row != null && (row.getStatus() == null || row.getStatus() != 1)) {
				return true;
			}
		}
		return false;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void releaseCouponCodes(
			long companyId, long userId, long orderId, boolean alreadyConfirmed, List<String> codes) {
		if (CollectionUtils.isEmpty(codes)) {
			return;
		}
		java.util.LinkedHashSet<String> wanted = new java.util.LinkedHashSet<>();
		for (String raw : codes) {
			if (StringUtils.hasText(raw)) {
				wanted.add(raw.trim());
			}
		}
		if (wanted.isEmpty()) {
			return;
		}
		if (alreadyConfirmed) {
			if (skipConfirmedCouponReturn(companyId)) {
				return;
			}
			for (UserDiscount row : consumedCouponsForOrder(companyId, userId, orderId)) {
				if (row == null || !StringUtils.hasText(row.getCode()) || !wanted.contains(row.getCode().trim())) {
					continue;
				}
				if (row.getStatus() != null && row.getStatus() == 1) {
					continue;
				}
				if (orderCancelUserDiscountRestorePort != null) {
					orderCancelUserDiscountRestorePort.callbackUserCard(row.getCode(), orderId);
				}
			}
			return;
		}
		for (UserDiscount row : lockedCouponsForOrder(companyId, userId, orderId)) {
			if (row == null || !StringUtils.hasText(row.getCode()) || !wanted.contains(row.getCode().trim())) {
				continue;
			}
			if (!isUnusedStatus(row.getStatus()) || lockOrderIdOf(row) != orderId) {
				continue;
			}
			assertUpdated(userDiscountMapper.update(
					null,
					new LambdaUpdateWrapper<UserDiscount>()
							.eq(UserDiscount::getId, row.getId())
							.eq(UserDiscount::getCompanyId, companyId)
							.eq(UserDiscount::getUserId, userId)
							.eq(UserDiscount::getLockOrderId, orderId)
							.in(UserDiscount::getStatus, UNUSED_STATUSES)
							.set(UserDiscount::getLockOrderId, 0L)));
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void releaseCoupon(long companyId, long userId, long orderId, boolean alreadyConfirmed) {
		if (alreadyConfirmed) {
			if (skipConfirmedCouponReturn(companyId)) {
				return;
			}
			for (UserDiscount row : consumedCouponsForOrder(companyId, userId, orderId)) {
				if (row.getStatus() != null && row.getStatus() == 1) {
					continue;
				}
				if (orderCancelUserDiscountRestorePort != null) {
					orderCancelUserDiscountRestorePort.callbackUserCard(row.getCode(), orderId);
				}
			}
			return;
		}
		List<UserDiscount> locked = lockedCouponsForOrder(companyId, userId, orderId);
		for (UserDiscount row : locked) {
			if (!isUnusedStatus(row.getStatus())) {
				continue;
			}
			if (lockOrderIdOf(row) != orderId) {
				continue;
			}
			assertUpdated(userDiscountMapper.update(
					null,
					new LambdaUpdateWrapper<UserDiscount>()
							.eq(UserDiscount::getId, row.getId())
							.eq(UserDiscount::getCompanyId, companyId)
							.eq(UserDiscount::getUserId, userId)
							.eq(UserDiscount::getLockOrderId, orderId)
							.in(UserDiscount::getStatus, UNUSED_STATUSES)
							.set(UserDiscount::getLockOrderId, 0L)));
		}
	}

	private void confirmLockedViaMapper(long companyId, long userId, long orderId, UserDiscount row) {
		assertUpdated(userDiscountMapper.update(
				null,
				new LambdaUpdateWrapper<UserDiscount>()
						.eq(UserDiscount::getId, row.getId())
						.eq(UserDiscount::getCompanyId, companyId)
						.eq(UserDiscount::getUserId, userId)
						.eq(UserDiscount::getLockOrderId, orderId)
						.in(UserDiscount::getStatus, UNUSED_STATUSES)
						.set(UserDiscount::getStatus, 2)
						.set(UserDiscount::getLockOrderId, 0L)
						.set(UserDiscount::getConsumeOuterStr, CONSUME_OUTER_ORDER)
						.set(UserDiscount::getTransId, String.valueOf(orderId))));
		lastStatus = 2;
	}

	private List<UserDiscount> lockedCouponsForOrder(long companyId, long userId, long orderId) {
		LambdaQueryWrapper<UserDiscount> filter = new LambdaQueryWrapper<UserDiscount>()
				.eq(UserDiscount::getCompanyId, companyId)
				.eq(UserDiscount::getUserId, userId)
				.eq(UserDiscount::getLockOrderId, orderId);
		List<UserDiscount> rows = userDiscountMapper.selectList(filter);
		if (rows != null && !rows.isEmpty()) {
			return rows;
		}
		UserDiscount one = userDiscountMapper.selectOne(filter.last("LIMIT 1"));
		if (one == null) {
			return List.of();
		}
		return List.of(one);
	}

	private List<UserDiscount> consumedCouponsForOrder(long companyId, long userId, long orderId) {
		String orderToken = String.valueOf(orderId);
		List<UserDiscount> byTransId = userDiscountMapper.selectList(new LambdaQueryWrapper<UserDiscount>()
				.eq(UserDiscount::getCompanyId, companyId)
				.eq(UserDiscount::getUserId, userId)
				.eq(UserDiscount::getTransId, orderToken));
		if (byTransId != null && !byTransId.isEmpty()) {
			return byTransId;
		}
		UserDiscount one = userDiscountMapper.selectOne(new LambdaQueryWrapper<UserDiscount>()
				.eq(UserDiscount::getCompanyId, companyId)
				.eq(UserDiscount::getUserId, userId)
				.eq(UserDiscount::getTransId, orderToken)
				.last("LIMIT 1"));
		if (one != null) {
			return List.of(one);
		}
		return new ArrayList<>(lockedCouponsForOrder(companyId, userId, orderId));
	}

	private UserDiscount loadUserCoupon(long companyId, long userId, String code) {
		return userDiscountMapper.selectOne(new LambdaQueryWrapper<UserDiscount>()
				.eq(UserDiscount::getCompanyId, companyId)
				.eq(UserDiscount::getCode, code)
				.eq(UserDiscount::getUserId, userId)
				.last("LIMIT 1"));
	}

	private static long lockOrderIdOf(UserDiscount row) {
		return row.getLockOrderId() == null ? 0L : row.getLockOrderId();
	}

	private static boolean isUnusedStatus(Integer status) {
		return status != null && (status == 1 || status == 4);
	}

	private static void assertUpdated(int rows) {
		if (rows < 1) {
			throw new ResourceException("优惠券不可用");
		}
	}

	/** 达摩积分对接打开时，已核销券由 CRM 侧处理，本系统取消不退回。 */
	private boolean skipConfirmedCouponReturn(long companyId) {
		return dmCrmSettingReadPort != null
				&& companyId > 0L
				&& dmCrmSettingReadPort.isPointIntegrationOpen(companyId);
	}
}