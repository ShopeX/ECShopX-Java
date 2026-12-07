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

package cn.shopex.ecshopx.reservation.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；可用预约项目**参数校验失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>证据：{@code WxappCanReservationRightsParamValidator} 收集字段错误后抛
 * {@code ResourceException("获取权益列表出错.")}（**无 embedded code → 422**）。
 * **字段级 errors 收集在局部 Map 中但从未附加到异常，故响应里没有 errors 键**。
 *
 * <p>触发条件（page 与 pageSize **都必填**）：
 * <ul>
 *   <li>缺失/空白 → "{field} 字段是必须的。"</li>
 *   <li>非整数或超出 int 范围 → "{field} 必须是一个整数。"</li>
 *   <li>&lt;1 → "{field} 必须至少为 1。"</li>
 *   <li>pageSize &gt;100 → "pageSize 不能大于 100。"</li>
 * </ul>
 * 以上仅决定是否有错，**具体文案不出现在响应中**，响应 message 恒为「获取权益列表出错.」。
 */
@Schema(
		name = "ReservationFrontCanRightsParamFailEnvelope",
		description = "可用预约项目参数失败信封（HTTP 200，data.status_code=422，无 errors）")
public class ReservationFrontCanRightsParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ReservationFrontCanRightsParamFailDataDoc data;

	@Schema(name = "ReservationFrontCanRightsParamFailData")
	public static class ReservationFrontCanRightsParamFailDataDoc {

		@Schema(description = "错误文案，固定「获取权益列表出错.」", example = "获取权益列表出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}