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
 * 仅 OpenAPI 文档；导购购物车数量**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**您的账号有误**（服务内硬编码），三种触发（均按宽松 long 解析，非数字 → 0）：
 * <ul>
 *   <li>{@code session_salesperson_id} ≤0 —— **Redis 会话里的导购 ID**（鉴权层会用库表值覆盖 salesperson_id，
 *       故必须单独校验会话原值）</li>
 *   <li>{@code salesperson_id} ≤0 —— 鉴权层从库表写回的导购 ID</li>
 *   <li>{@code company_id} ≤0</li>
 * </ul>
 *
 * <p>**注意**：同控制器其他端点把 company_id 无效归为 400「企业信息有误」，
 * **本端点统一为 422「您的账号有误」**。
 */
@Schema(
		name = "SalespersonFrontCartCountBizFailEnvelope",
		description = "导购购物车数量业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontCartCountBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontCartCountBizFailDataDoc data;

	@Schema(name = "SalespersonFrontCartCountBizFailData")
	public static class SalespersonFrontCartCountBizFailDataDoc {

		@Schema(description = "错误文案，固定「您的账号有误」", example = "您的账号有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}