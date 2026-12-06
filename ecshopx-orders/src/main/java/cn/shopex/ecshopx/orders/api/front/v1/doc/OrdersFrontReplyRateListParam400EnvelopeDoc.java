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
 * 仅 OpenAPI 文档；H5 回复列表参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 唯一可证文案（front WxappTradeRateController.getReplyRateList）：参数异常（rate_id query 缺失/空白/\"0\"）。
 * page/pageSize 宽松解析（page ≤0/非数字回退 1；pageSize 负数/非数字回退 20，**0 合法 → 只回计数**）。
 */
@Schema(
		name = "OrdersFrontReplyRateListParam400Envelope",
		description = "回复列表参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontReplyRateListParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontReplyRateListParam400DataDoc data;

	@Schema(name = "OrdersFrontReplyRateListParam400Data")
	public static class OrdersFrontReplyRateListParam400DataDoc {

		@Schema(description = "错误文案，固定 参数异常", example = "参数异常")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}