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

import java.util.List;

/**
 * 订单优惠券资源：冻结占用、确认核销、释放占用或回退。
 */
public interface OrderCouponResourcePort {

	void freezeCoupon(long companyId, long userId, long orderId, List<String> codes);

	void confirmCoupon(long companyId, long userId, long orderId);

	void releaseCoupon(long companyId, long userId, long orderId, boolean alreadyConfirmed);

	/** 券仍锁定在该订单上、尚未核销。 */
	boolean hasUnconfirmedCoupon(long companyId, long userId, long orderId);

	/** 券仍锁定，或已核销尚未回退。 */
	default boolean hasUnreleasedCoupon(
			long companyId, long userId, long orderId, boolean alreadyConfirmed) {
		return false;
	}

	/** 仅释放指定券码；已支付回退时跳过已是未使用状态的券。 */
	default void releaseCouponCodes(
			long companyId,
			long userId,
			long orderId,
			boolean alreadyConfirmed,
			List<String> codes) {}
}
