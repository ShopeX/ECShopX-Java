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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；企微导购鉴权失败信封（**真实 HTTP 401**）。
 *
 * <p>证据：{@code QywxSalespersonAuthInterceptor.writeDingoJson} 直写
 * {@code {"data":{message,code:401001,status_code:401}}}，HTTP 状态 **401**（非嵌入 200）。
 *
 * <p>可证文案（{@code WxappSalespersonSessionAuthService.authenticate}）：
 * <ul>
 *   <li>Failed to authenticate because of bad credentials or an invalid authorization header. —— 缺 x-wxapp-session</li>
 *   <li>Unable to authenticate wxapp user. —— Redis 会话缺失/非法 JSON/空、company_id 非正、
 *       work_userid 空白、salesperson_type 空白</li>
 *   <li>当前手机号无权限 —— 按 company_id + work_userid + 允许类型 + is_valid=true 查无导购行</li>
 *   <li>会话与库不一致 —— 会话 salesperson_type 与库行不一致</li>
 * </ul>
 *
 * <p>**允许类型**：请求头 {@code salesperson-type} 有值时只允许该类型，否则允许 {@code admin} 与 {@code verification_clerk}。
 */
@Schema(
		name = "SalespersonFrontQywxAuth401Envelope",
		description = "企微导购鉴权失败（真实 HTTP 401，Dingo 信封 code=401001）")
public class SalespersonFrontQywxAuth401EnvelopeDoc {

	@Schema(description = "鉴权失败 data（拦截器直写）")
	public SalespersonFrontQywxAuth401Data data;

	@Schema(name = "SalespersonFrontQywxAuth401Data")
	public static class SalespersonFrontQywxAuth401Data {

		@Schema(
				description = "错误文案（见类注释列举的可达分支）",
				example = "Unable to authenticate wxapp user.")
		public String message;

		@Schema(description = "业务码，固定 401001", example = "401001")
		public Integer code;

		@Schema(description = "状态码，固定 401（HTTP 亦为 401）", example = "401")
		public Integer status_code;
	}
}