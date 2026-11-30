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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；管理员待支付订单挂单成功信封，对应
 * {@code ApiResult.ok(OperatorPendingOrderService.toPendingResultMap(entity))}：data 恒 9 键。
 * pending_type 固定 order；pending_data 为 {@code {"order_id":"..."}} JSON <b>字符串</b>（未解析）。
 */
@Schema(name = "CompanysOperatorOrderPendingSuccessEnvelope")
public class CompanysOperatorOrderPendingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建挂单行（恒 9 键，CompanysOperatorOrderPendingData）")
	public CompanysOperatorOrderPendingDataDoc data;

	@Schema(name = "CompanysOperatorOrderPendingData")
	public static class CompanysOperatorOrderPendingDataDoc {

		@Schema(description = "挂单 ID（operator_pending_order 自增主键，插入后回填）", example = "1")
		public Long pending_id;

		@Schema(description = "租户 ID（JWT company_id）", example = "100")
		public Long company_id;

		@Schema(description = "店铺 ID（入参 distributor_id，缺省 0=总部）", example = "0")
		public Long distributor_id;

		@Schema(description = "操作员 ID（JWT 当前 acting：Operator operator_id / POS pos_store_account_id，回退 id）", example = "1")
		public Long operator_id;

		@Schema(description = "会员 ID（入参 user_id，缺省 0；仅落库归属）", example = "5")
		public Long user_id;

		@Schema(description = "挂单类型，本接口固定 order", example = "order")
		public String pending_type;

		@Schema(
				description = "订单挂单载荷 JSON 字符串（未解析）：{\"order_id\":\"入参 order_id trim 后\"}",
				example = "{\"order_id\":\"202411300001\"}")
		public String pending_data;

		@Schema(description = "创建时间（Unix 秒，插入时当前时间）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，与 created 同值）", example = "1700000000")
		public Integer updated;
	}
}