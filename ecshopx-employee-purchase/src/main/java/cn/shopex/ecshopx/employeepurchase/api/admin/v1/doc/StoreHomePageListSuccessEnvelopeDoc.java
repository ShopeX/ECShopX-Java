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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；内购模版列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({list,total_count})}，
 * StoreHomePageAdminController:94-95）。data 恒 2 键 list（模版行数组，13 键）+ total_count（总数）。
 * 证据：{@code StoreHomePageService.getList}（:73-79）selectPage → out.put("list"/"total_count")；按 id DESC。
 * 只读查询，无写库。@Activated(routeAlias="employeepurchase.store_home_page.list")。
 */
@Schema(name = "StoreHomePageListSuccessEnvelope")
public class StoreHomePageListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键 list + total_count）")
	public StoreHomePageListDataDoc data;

	@Schema(name = "StoreHomePageListData")
	public static class StoreHomePageListDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = StoreHomePageListRowDoc.class),
				arraySchema = @Schema(description = "内购模版行数组（按 id DESC；空则 []）"))
		public List<StoreHomePageListRowDoc> list;

		@Schema(description = "模版总数（selectPage total）", example = "1")
		public Long total_count;
	}
}