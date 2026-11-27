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

package cn.shopex.ecshopx.common.dispatch;

/**
 * 预售尾款支付通知调度端口（ECX-11315）：定金完成后按订单快照 {@code tail_start} 投递延迟任务。
 */
public interface PresaleTailPayNoticeSchedulePort {

	/**
	 * @param tailStartEpoch 尾款开始时刻（epoch 秒）；已过期时实现可立即投递
	 */
	void scheduleAtTailStart(long companyId, long orderId, int tailStartEpoch);
}
