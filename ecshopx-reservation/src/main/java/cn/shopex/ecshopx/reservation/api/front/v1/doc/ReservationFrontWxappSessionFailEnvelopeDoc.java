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
 * 仅 OpenAPI 文档；wxapp session 鉴权失败信封（**HTTP 仍 200**）。
 *
 * <p>证据：{@code WxappMemberSessionAuthenticationFilter.writeDingoStyle} ——
 * 无论 400 还是 401 分支都 {@code response.setStatus(SC_OK)}，
 * 体为 {@code {"data":{message,status_code}}}（**只有两键，无 code**）。
 *
 * <p>适用范围：Spring Security {@code securityMatcher("/api/v1/wxapp/**")} 链下的全部端点。
 * <ul>
 *   <li>缺少 / 空白 {@code x-wxapp-session} 请求头 → message「缺少请求头 x-wxapp-session.」，status_code **400**</li>
 *   <li>session 解析失败（Redis 无值 / JSON 非法 / 无 open_id / 查无微信用户 / 无 authorizer_appid /
 *       appid 未绑定公司）→ message「Unable to authenticate wxapp user.」，status_code **401**</li>
 * </ul>
 */
@Schema(
		name = "ReservationFrontWxappSessionFailEnvelope",
		description = "wxapp session 鉴权失败信封（HTTP 200，data.status_code=400 或 401）")
public class ReservationFrontWxappSessionFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public ReservationFrontWxappSessionFailDataDoc data;

	@Schema(name = "ReservationFrontWxappSessionFailData")
	public static class ReservationFrontWxappSessionFailDataDoc {

		@Schema(
				description = "错误文案（缺少请求头 x-wxapp-session. / Unable to authenticate wxapp user.）",
				example = "缺少请求头 x-wxapp-session.")
		public String message;

		@Schema(
				description = "嵌入状态码：400 缺请求头 / 401 session 无效（**HTTP 实际仍为 200**）",
				example = "400",
				allowableValues = {"400", "401"})
		public Integer status_code;
	}
}