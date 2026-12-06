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
 * 仅 OpenAPI 文档；H5 评价点赞业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（front WxappTradeRateController.ratePraise / WxappTradeRatePraiseService）：
 * 参数错误（claims 与 query 回退后 user_id/company_id 仍≤0；path rate_id 空白/\"0\"；点赞计数超 Integer.MAX_VALUE）；
 * 评价不存在（rate_id 非 Long/负数；company_id+rate_id 查无）。
 */
@Schema(
		name = "OrdersFrontRatePraiseBizFailEnvelope",
		description = "评价点赞业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontRatePraiseBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontRatePraiseBizFailDataDoc data;

	@Schema(name = "OrdersFrontRatePraiseBizFailData")
	public static class OrdersFrontRatePraiseBizFailDataDoc {

		@Schema(description = "错误文案（参数错误 / 评价不存在）", example = "评价不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}