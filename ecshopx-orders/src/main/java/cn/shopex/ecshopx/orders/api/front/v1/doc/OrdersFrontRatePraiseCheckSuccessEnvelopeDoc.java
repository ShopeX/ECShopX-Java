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
 * 仅 OpenAPI 文档；H5 评价点赞验证成功信封（标准 ApiResult，front WxappTradeRateController.ratePraiseCheck）。
 * 证据：WxappTradeRatePraiseCheckService.ratePraiseCheck —— data 恒 1 键 status（布尔）：
 * Redis Hash ratePraiseUser:{company_id}:{rate_id}[user_id] 存在且非 0/非空/非 false → true，否则 false。
 * **不校验评价存在性**（仅查 Redis）。副作用：无（只读 Redis）。
 */
@Schema(name = "OrdersFrontRatePraiseCheckSuccessEnvelope")
public class OrdersFrontRatePraiseCheckSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "点赞状态（恒 1 键）")
	public OrdersFrontRatePraiseCheckDataDoc data;

	@Schema(name = "OrdersFrontRatePraiseCheckData")
	public static class OrdersFrontRatePraiseCheckDataDoc {

		@Schema(description = "当前用户是否已赞该评价", example = "true")
		public Boolean status;
	}
}