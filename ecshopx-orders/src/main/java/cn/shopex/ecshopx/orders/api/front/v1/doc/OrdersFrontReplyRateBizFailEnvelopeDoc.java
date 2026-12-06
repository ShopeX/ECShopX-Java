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
 * 仅 OpenAPI 文档；H5 评价回复业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 唯一可证文案（WxappTradeRateReplyRateService）：未查询到更新数据（seller 分支 trade_rate.is_reply UPDATE 0 行，
 * 即 company_id+rate_id 查无）。buyer 分支不校验评价存在性。
 * **嵌入 400**：参数异常/评论不能为空！（BadRequestException，见 Param400 信封）。
 */
@Schema(
		name = "OrdersFrontReplyRateBizFailEnvelope",
		description = "评价回复业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontReplyRateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontReplyRateBizFailDataDoc data;

	@Schema(name = "OrdersFrontReplyRateBizFailData")
	public static class OrdersFrontReplyRateBizFailDataDoc {

		@Schema(description = "错误文案，固定 未查询到更新数据", example = "未查询到更新数据")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}