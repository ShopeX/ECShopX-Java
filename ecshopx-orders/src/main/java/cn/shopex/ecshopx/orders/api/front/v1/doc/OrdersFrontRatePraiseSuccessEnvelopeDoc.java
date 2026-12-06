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
 * 仅 OpenAPI 文档；H5 评价点赞成功信封（标准 ApiResult，front WxappTradeRateController.ratePraise）。
 * 证据：WxappTradeRatePraiseService.ratePraise:50-100 —— data 恒 1 键 count（**切换语义**：
 * 已赞 → 取消赞 Redis ratePraise -1 后回读计数；未赞 → +1 并记 ratePraiseUser:{company}:{rate}[user]=时间戳）。
 * 副作用：**GET 有写副作用**——Redis Hash ratePraise ±1、ratePraiseUser 记录/删除；无 DB 写入。
 * 计数超 Integer.MAX_VALUE → 422 参数错误。
 */
@Schema(name = "OrdersFrontRatePraiseSuccessEnvelope")
public class OrdersFrontRatePraiseSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "点赞结果（恒 1 键）")
	public OrdersFrontRatePraiseDataDoc data;

	@Schema(name = "OrdersFrontRatePraiseData")
	public static class OrdersFrontRatePraiseDataDoc {

		@Schema(description = "切换后的点赞总数", example = "4")
		public Integer count;
	}
}