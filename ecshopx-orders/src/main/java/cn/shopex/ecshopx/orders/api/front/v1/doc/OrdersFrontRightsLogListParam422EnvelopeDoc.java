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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 核销记录参数失败信封（**HTTP 仍 200**，DINGO resource 路径嵌入码覆写：
 * BadRequestException("获取权益列表出错", fieldErrors, **422**) → {"data":{message,status_code:422}}）。
 * 唯一可证文案（RightsFrontWxappGetRightsLogListService）：获取权益列表出错 ——
 * page/pageSize 缺失/空白（validation.required）；非整数（validation.integer）；page<1 或 pageSize<1（validation.min.numeric）；
 * pageSize>50（validation.max.numeric）。
 * 注：fieldErrors（字段 → 校验码）随异常携带，但 DINGO 信封不展开该字段（GlobalExceptionHandler 仅 message/status_code）。
 */
@Schema(
		name = "OrdersFrontRightsLogListParam422Envelope",
		description = "核销记录参数失败信封（HTTP 200，data.status_code=422——BadRequest 嵌入码覆写）")
public class OrdersFrontRightsLogListParam422EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontRightsLogListParam422DataDoc data;

	@Schema(name = "OrdersFrontRightsLogListParam422Data")
	public static class OrdersFrontRightsLogListParam422DataDoc {

		@Schema(description = "错误文案，固定 获取权益列表出错", example = "获取权益列表出错")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}