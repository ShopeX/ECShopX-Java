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
 * 仅 OpenAPI 文档；H5 用户评价空转成功信封（**data 恒 {status:0}**）。
 * 证据：WxappTradeRateAddRateTxService.addRateInternal —— rates 全部行因同单同 item 已有评价被跳过
 * → result 为空 → {status:0}（不写库、不更新订单 is_rate）。
 */
@Schema(name = "OrdersFrontRateCreateIdleEnvelope", description = "用户评价空转成功信封（全部行重复跳过，data 恒 {status:0}）")
public class OrdersFrontRateCreateIdleEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "空转结果（恒 1 键）")
	public OrdersFrontRateCreateIdleDataDoc data;

	@Schema(name = "OrdersFrontRateCreateIdleData")
	public static class OrdersFrontRateCreateIdleDataDoc {

		@Schema(description = "恒 0（全部行重复跳过）", example = "0")
		public Integer status;
	}
}