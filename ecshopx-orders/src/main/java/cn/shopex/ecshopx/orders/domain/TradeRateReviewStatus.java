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

package cn.shopex.ecshopx.orders.domain;

/** 商品评价审核状态（trade_rate.review_status） */
public final class TradeRateReviewStatus {

	/** 待审核：已提交未审核，前台不展示 */
	public static final String PENDING = "PENDING";

	/** 已发布：审核通过，前台展示 */
	public static final String PUBLISHED = "PUBLISHED";

	/** 已驳回：审核不通过，前台不展示，可修改后重新提交（最多 3 次） */
	public static final String REJECTED = "REJECTED";

	/** 已下架：已发布后被后台下架，前台不展示，可直接重新发布 */
	public static final String OFFLINE = "OFFLINE";

	/** 最多重新提交次数 */
	public static final int MAX_RESUBMIT_COUNT = 3;

	private TradeRateReviewStatus() {}

	public static boolean isValid(String status) {
		return PENDING.equals(status)
				|| PUBLISHED.equals(status)
				|| REJECTED.equals(status)
				|| OFFLINE.equals(status);
	}
}
