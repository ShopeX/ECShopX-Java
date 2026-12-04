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

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取店铺导购员权限集合成功信封（**非 ApiResult：控制器直接返回 {"data":map}，无 code/msg 键**）。
 * data 为**硬编码键控 Map**（SalespersonRoleListService）：1=发货管理、2=导购数据、3=售后管理、4=订单操作记录。
 * 无入参、无 JWT 读取（仅 AdminAuth 拦截器 + @Activated）；纯静态只读；GET 不触发 @ShopLog。
 * @Activated(routeAlias="distribution.salesman.role.list")。
 */
@Schema(name = "SalespersonRoleListSuccessEnvelope")
public class SalespersonRoleListSuccessEnvelopeDoc {

	@Schema(description = "权限键控 Map（恒 4 键）")
	public SalespersonRoleListDataDoc data;

	@Schema(name = "SalespersonRoleListData")
	public static class SalespersonRoleListDataDoc {

		@Schema(description = "发货管理")
		@JsonProperty("1")
		public SalespersonRoleListEntryDoc _1;

		@Schema(description = "导购数据")
		@JsonProperty("2")
		public SalespersonRoleListEntryDoc _2;

		@Schema(description = "售后管理")
		@JsonProperty("3")
		public SalespersonRoleListEntryDoc _3;

		@Schema(description = "订单操作记录")
		@JsonProperty("4")
		public SalespersonRoleListEntryDoc _4;
	}
}
