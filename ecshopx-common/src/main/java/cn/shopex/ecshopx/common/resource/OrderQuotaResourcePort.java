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
 * 订单限购 / 限时特惠额度：占坑、确认、释放。
 */
public interface OrderQuotaResourcePort {

	void reserveQuota(long companyId, long userId, long orderId, List<OrderResourceLine> lines);

	void confirmQuota(long companyId, long orderId);

	void releaseQuota(long companyId, long userId, long orderId, List<OrderResourceLine> lines);

	/** 该订单仍有 RESERVED 限购占坑。 */
	boolean hasUnconfirmedQuota(long companyId, long orderId);

	/** 该订单仍有 RESERVED/CONFIRMED 且剩余数量的限购或限时特惠占坑。 */
	default boolean hasUnreleasedQuota(long companyId, long orderId) {
		return false;
	}

	/** 该订单该限购行仍占用的数量；0 表示已释放或不存在。 */
	default int unreleasedLimitQty(
			long companyId, long orderId, long limitId, long itemId, long distributorId) {
		return 0;
	}

	/** 该订单仍有未释放的秒杀限购。 */
	default boolean hasUnreleasedSeckillQuota(long companyId, long orderId) {
		return false;
	}

	/** 该订单仍有未释放的预售会员限购占坑。 */
	default boolean hasUnreleasedPresaleLimit(long companyId, long orderId) {
		return false;
	}

	/** 该订单当前仍占用的预售会员限购件数。 */
	default int unreleasedPresaleLimitQty(long companyId, long orderId) {
		return hasUnreleasedPresaleLimit(companyId, orderId) ? 1 : 0;
	}
}
