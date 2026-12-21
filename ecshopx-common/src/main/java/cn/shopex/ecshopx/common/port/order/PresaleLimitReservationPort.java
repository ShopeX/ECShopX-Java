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

package cn.shopex.ecshopx.common.port.order;

/**
 * 预售会员限购占坑（ECX-11608）：单表 SSOT，不计历史灌数订单。
 *
 * <p>{@code RESERVED}/{@code CONSUMED} 计入限购；{@code RELEASED} 不计。售后仅退款不回退。
 */
public interface PresaleLimitReservationPort {

	/** 已占用件数（status∈{RESERVED,CONSUMED}）。 */
	long sumActiveQty(long companyId, long userId, long goodsId);

	/** 创单限购双检：持用户+SPU 锁后校验，超出抛 {@link cn.shopex.ecshopx.common.exception.ResourceException}。 */
	void ensureWithinLimit(long companyId, long userId, long goodsId, int limitNum, int requestedQty);

	/** 创单成功：写入 RESERVED（幂等：同订单已存在则跳过）。 */
	void reserve(long companyId, long userId, long goodsId, long orderId, int qty);

	/** 定金/全款节点首次 PAYED：RESERVED → CONSUMED。 */
	void consume(long companyId, long orderId);

	/** 关单/取消：RESERVED 或 CONSUMED → RELEASED。 */
	void release(long companyId, long orderId);

	/** 该订单仍有 RESERVED/CONSUMED 预售限购占坑。 */
	default boolean hasUnreleased(long companyId, long orderId) {
		return false;
	}

	/** 当前仍占用件数；0 表示已释放或不存在。 */
	default int unreleasedQty(long companyId, long orderId) {
		return hasUnreleased(companyId, orderId) ? 1 : 0;
	}

	/**
	 * 将占坑件数回退到剩余未取消数量。{@code remainingQty <= 0} 时整单 RELEASED。
	 * 已达到目标件数时保持不变，便于 leftover 重试。
	 */
	default void releaseToRemainingQty(long companyId, long orderId, int remainingQty) {
		if (remainingQty <= 0) {
			release(companyId, orderId);
		}
	}
}