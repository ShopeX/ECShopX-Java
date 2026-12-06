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
 * 仅 OpenAPI 文档；H5 点赞状态参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 唯一可证文案（front WxappTradeRateController.ratePraiseStatus）：参数异常
 * （rate_ids query 缺失/空串/\"0\"——先于 JSON 解析）。
 * **嵌入 422**：参数错误（claims ids≤0；JSON 解析失败/非数组/元素 null/嵌套/布尔/浮点/0/空数组，见 BizFail 信封）。
 */
@Schema(
		name = "OrdersFrontRatePraiseStatusParam400Envelope",
		description = "点赞状态参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontRatePraiseStatusParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontRatePraiseStatusParam400DataDoc data;

	@Schema(name = "OrdersFrontRatePraiseStatusParam400Data")
	public static class OrdersFrontRatePraiseStatusParam400DataDoc {

		@Schema(description = "错误文案，固定 参数异常", example = "参数异常")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}