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

/**
 * 预售开售通知调度端口（ECX-11314）：配置保存后按「开售时间前 10 分钟」投递延迟任务。
 *
 * <p>开售时间 = 定金预售 {@code deposit_start} / 全款预售 {@code full_start}；payload {@code target_epoch}
 * 仍为开售时刻，供消费端校验配置未变更。
 */
public interface PresaleStartNoticeSchedulePort {

	/**
	 * @param saleStartEpoch 开售时刻（epoch 秒）；已过期时实现可立即投递
	 */
	void scheduleAtSaleStart(long companyId, long goodsId, int saleStartEpoch);
}
