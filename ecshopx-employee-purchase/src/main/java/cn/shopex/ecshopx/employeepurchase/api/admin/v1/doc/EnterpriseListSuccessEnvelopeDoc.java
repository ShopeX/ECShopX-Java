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
 * 仅 OpenAPI 文档；获取企业列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({total_count,list})}，
 * EnterpriseController:175-189）。data 恒 2 键 total_count + list（企业行 20 键）。
 * 证据：{@code EnterpriseListService.getEnterprisesList}（:131-177）selectPage → result.put("total_count"/"list")；按 sort ASC, created DESC；空则 list=[]。
 * 只读查询，无写库。@Activated(routeAlias="employeepurchase.enterprise.list")。
 */
@Schema(name = "EnterpriseListSuccessEnvelope")
public class EnterpriseListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键 total_count + list）")
	public EnterpriseListDataDoc data;

	@Schema(name = "EnterpriseListData")
	public static class EnterpriseListDataDoc {

		@Schema(description = "企业总数（selectPage total）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = EnterpriseListRowDoc.class),
				arraySchema = @Schema(description = "企业行数组（按 sort ASC, created DESC；空则 []）"))
		public List<EnterpriseListRowDoc> list;
	}
}