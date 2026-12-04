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
 * 仅 OpenAPI 文档；导购员客诉列表成功信封（**非 ApiResult：控制器直接返回 {"data":body}，无 code/msg 键**）。
 * data 恒 2 键：total_count（COUNT，Integer；空态 0）+ list（21 键行数组）。
 * pageSize>0 → 分页（page 非数字/缺省 → 0 交 MP 归一第 1 页）；**pageSize ≤0/非数字 → 全量返回**。
 * 只读；GET 不触发 @ShopLog。@Activated(routeAlias="distribution.salesmancustomercomplaints.list.get")。
 */
@Schema(name = "SalespersonComplaintListSuccessEnvelope")
public class SalespersonComplaintListSuccessEnvelopeDoc {

	@Schema(description = "业务数据（恒 2 键；无 code/msg 信封键）")
	public SalespersonComplaintListDataDoc data;

	@Schema(name = "SalespersonComplaintListData")
	public static class SalespersonComplaintListDataDoc {

		@Schema(description = "总条数（COUNT）", example = "1")
		public Integer total_count;

		@Schema(description = "客诉行数组（21 键；空 []）")
		public java.util.List<SalespersonComplaintListRowDoc> list;
	}
}
