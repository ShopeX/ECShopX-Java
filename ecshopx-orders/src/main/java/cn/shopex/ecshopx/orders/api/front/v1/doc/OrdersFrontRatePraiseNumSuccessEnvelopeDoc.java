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
 * 仅 OpenAPI 文档；H5 点赞数量成功信封（标准 ApiResult，front WxappTradeRateController.ratePraiseNum）。
 * 证据：WxappTradeRatePraiseNumService.ratePraiseNum —— data 恒 1 键 count（int）：
 * Redis Hash ratePraise[rate_id]，缺失/空白/\"0\"/非数字 → 0。
 * **不校验评价存在性**（仅查 Redis）。副作用：无（只读 Redis）。
 */
@Schema(name = "OrdersFrontRatePraiseNumSuccessEnvelope")
public class OrdersFrontRatePraiseNumSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "点赞数量（恒 1 键）")
	public OrdersFrontRatePraiseNumDataDoc data;

	@Schema(name = "OrdersFrontRatePraiseNumData")
	public static class OrdersFrontRatePraiseNumDataDoc {

		@Schema(description = "该评价点赞总数（缺失/非数字 → 0）", example = "3")
		public Integer count;
	}
}