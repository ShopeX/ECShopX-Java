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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取店铺导购员列表成功信封（**非 ApiResult：控制器直接返回 {"data":body}，无 code/msg 键**）。
 * data 恒 4 键：total_count（COUNT）+ list（32 键行）+ filter（条件回显）+ shopIds（merchant 有效店铺数组；其他 operator_type []）。
 * merchant 无有效店铺且未传 distributor_id → 恒空（1=0）。pageSize ≤0/非数字 → 全量；page 非数字 → 1。
 * 只读（多表 SELECT + 解密）；GET 不触发 @ShopLog。@Activated(routeAlias="distribution.salesman.list.get")。
 */
@Schema(name = "SalespersonSalesmansSuccessEnvelope")
public class SalespersonSalesmansSuccessEnvelopeDoc {

	@Schema(description = "结果（恒 4 键）")
	public SalespersonSalesmansDataDoc data;

	@Schema(name = "SalespersonSalesmansData")
	public static class SalespersonSalesmansDataDoc {

		@Schema(description = "总条数（COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "导购员行数组（32 键）")
		public java.util.List<SalespersonSalesmansRowDoc> list;

		@Schema(description = "筛选条件回显")
		public SalespersonSalesmansFilterDoc filter;

		@Schema(description = "merchant 有效店铺 ID 数组（非 merchant → []）", example = "[]")
		public java.util.List<Long> shopIds;
	}
}
