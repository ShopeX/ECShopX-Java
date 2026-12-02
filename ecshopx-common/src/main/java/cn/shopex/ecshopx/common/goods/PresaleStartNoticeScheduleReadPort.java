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

package cn.shopex.ecshopx.common.goods;

import java.util.OptionalInt;

/**
 * 预售开售通知：读取当前可调度开售时刻（ECX-11314 消费端幂等校验）。
 *
 * <p>仅在 {@code enabled=true} 且 {@code end_status=running} 时返回开售 epoch；否则 empty。
 * 开售时刻与保存侧一致：定金 {@code deposit_start}，全款 {@code full_start}。
 */
public interface PresaleStartNoticeScheduleReadPort {

	/**
	 * @return 当前应触发通知的开售秒；不可调度时 {@link OptionalInt#empty()}
	 */
	OptionalInt resolveScheduledSaleStartEpoch(long companyId, long goodsId);
}