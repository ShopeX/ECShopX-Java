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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除评价业务失败信封（HTTP 仍 200）：
 * OrdersAdminV1ExceptionAdvice（HIGHEST_PRECEDENCE）渲染 Resource →
 * {@code {"data":{message,status_code:422}}}（嵌入码缺省 422；无字段错误/业务码）。
 * message：「参数缺失」（rate_id 空白）/「未查询到更新数据」（rate_id 查无或 UPDATE 0 行，事务回滚）。
 * 非数字 rate_id **不做格式校验**（字符串原样 eq → 查无 → 未查询到更新数据）。
 */
@Schema(
		name = "OrdersTradeRateDeleteBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class OrdersTradeRateDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersTradeRateDeleteBizFailDataDoc data;

	@Schema(name = "OrdersTradeRateDeleteBizFailData")
	public static class OrdersTradeRateDeleteBizFailDataDoc {

		@Schema(description = "错误文案：参数缺失 / 未查询到更新数据", example = "未查询到更新数据")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}