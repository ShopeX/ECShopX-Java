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
 * 仅 OpenAPI 文档；获取企业员工列表成功信封（**标准 ApiResult**，{@code ApiResult.ok({total_count,list,datapass_block})}，
 * EmployeeController:118-130）。data 恒 3 键 total_count + list（员工行 19 键）+ datapass_block（x-datapass-block 回显）。
 * 证据：{@code EmployeeListService.getList}（:184-204）result.put("total_count"/"list"/"datapass_block")；
 * datapass_block 真值时 name/mobile/member_mobile 脱敏。只读查询，无写库。@Activated(routeAlias="employeepurchase.employee.list")。
 */
@Schema(name = "EmployeeListSuccessEnvelope")
public class EmployeeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 3 键 total_count + list + datapass_block）")
	public EmployeeListDataDoc data;

	@Schema(name = "EmployeeListData")
	public static class EmployeeListDataDoc {

		@Schema(description = "员工总数（countList）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = EmployeeListRowDoc.class),
				arraySchema = @Schema(description = "员工行数组（19 键；空则 []）"))
		public List<EmployeeListRowDoc> list;

		@Schema(
				description = "x-datapass-block 回显（query 参数字符串原样回显；缺省 0；真值时列表 name/mobile/member_mobile 脱敏）",
				example = "0")
		public Object datapass_block;
	}
}