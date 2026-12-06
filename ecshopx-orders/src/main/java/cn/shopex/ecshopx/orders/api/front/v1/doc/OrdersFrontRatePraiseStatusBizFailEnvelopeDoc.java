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
 * 仅 OpenAPI 文档；H5 点赞状态业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 唯一可证文案（front WxappTradeRateController.ratePraiseStatus / WxappTradeRatePraiseStatusService）：参数错误 ——
 * claims company_id/user_id≤0；rate_ids JSON 解析失败/根非数组/元素 null/数组或对象/布尔/浮点数/整数 0/文本 "0"/空数组。
 * **嵌入 400**：参数异常（rate_ids 缺失/空串/"0"，见 Param400 信封）。
 */
@Schema(
		name = "OrdersFrontRatePraiseStatusBizFailEnvelope",
		description = "点赞状态业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontRatePraiseStatusBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontRatePraiseStatusBizFailDataDoc data;

	@Schema(name = "OrdersFrontRatePraiseStatusBizFailData")
	public static class OrdersFrontRatePraiseStatusBizFailDataDoc {

		@Schema(description = "错误文案，固定 参数错误", example = "参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}