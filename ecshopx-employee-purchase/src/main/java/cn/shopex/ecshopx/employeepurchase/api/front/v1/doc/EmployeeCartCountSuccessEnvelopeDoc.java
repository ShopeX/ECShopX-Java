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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 内购购物车计数成功信封（标准 ApiResult）。CartMapper.selectCartCountSummary：
 * SELECT COUNT(*) AS cart_count, COALESCE(SUM(num),0) AS item_count（四元组等值，不筛 is_checked/上架态）；空结果 → 两键均 0。只读。
 */
@Schema(name = "EmployeeCartCountSuccessEnvelope")
public class EmployeeCartCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "计数 data（恒 2 键）")
	public EmployeeCartCountData data;

	@Schema(name = "EmployeeCartCountData", description = "购物车计数（cart_count 行数 / item_count 数量合计）")
	public static class EmployeeCartCountData {

		@Schema(description = "购物车行数（COUNT(*)；无行 → 0）", example = "2")
		public Integer cart_count;

		@Schema(description = "数量合计（COALESCE(SUM(num),0)；无行 → 0）", example = "5")
		public Integer item_count;
	}
}
