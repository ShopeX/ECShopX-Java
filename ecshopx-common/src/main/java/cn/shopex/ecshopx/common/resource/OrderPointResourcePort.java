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

package cn.shopex.ecshopx.common.resource;

/**
 * 订单积分资源：冻结占用、确认扣减、释放占用或退回。
 */
public interface OrderPointResourcePort {

	void freezePoint(long companyId, long userId, long orderId, int point);

	void confirmPoint(long companyId, long userId, long orderId, int point);

	void releasePoint(long companyId, long userId, long orderId, int point, boolean alreadyConfirmed);

	/** 该订单积分尚未确认扣减（无对应扣减流水）。 */
	boolean hasUnconfirmedPoint(long companyId, long userId, long orderId, int point);

	/** 积分仍冻结，或已扣减尚未返还。 */
	default boolean hasUnreleasedPoint(
			long companyId, long userId, long orderId, int point, boolean alreadyConfirmed) {
		return false;
	}

	/**
	 * 未支付 leftover：会员冻结积分扣除其他未完成未支付订单占用后，是否仍覆盖本单积分。
	 * 已支付 leftover 仍按本单扣减/返还流水判断。
	 */
	default boolean hasUnreleasedPoint(
			long companyId,
			long userId,
			long orderId,
			int point,
			boolean alreadyConfirmed,
			int explainedFrozenByOtherOpenOrders) {
		return hasUnreleasedPoint(companyId, userId, orderId, point, alreadyConfirmed);
	}
}
