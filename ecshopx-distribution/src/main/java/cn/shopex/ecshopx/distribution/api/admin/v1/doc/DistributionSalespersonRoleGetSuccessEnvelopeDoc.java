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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取门店角色成功信封（**标准 ApiResult**，DistributorSalespersonRoleController:128-137）。
 * data 两形态（{@code DistributorSalesmanRoleReadService.getRoleInfo} 按 company_id + salesman_role_id selectOne）：
 * 1) 路径 id 空白/非数值/≤0（tryParsePathSalesmanRoleId empty）或角色不存在 → {@code ApiResult.ok(List.of())} → **[]（空数组）**；
 * 2) 命中 → 角色行恒 4 键（salesman_role_id Long、company_id Integer、role_name String、rule_ids JSON 数组原样）。
 * rule_ids 非数组/解析失败 → ResourceException「rule_ids 数据异常」（200 嵌入 422）。
 */
@Schema(name = "DistributionSalespersonRoleGetSuccessEnvelope")
public class DistributionSalespersonRoleGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "角色行（4 键对象）或 []（路径 id 无效/角色不存在）",
			oneOf = {DistributionSalespersonRoleGetRowDoc.class, DistributionSalespersonRoleGetEmptyArrayDoc.class})
	public Object data;

	@Schema(name = "DistributionSalespersonRoleGetRow", description = "门店角色行（恒 4 键）")
	public static class DistributionSalespersonRoleGetRowDoc {

		@Schema(description = "角色 ID", example = "1")
		public Long salesman_role_id;

		@Schema(description = "公司 ID（Integer）", example = "1")
		public Integer company_id;

		@Schema(description = "角色名称", nullable = true, example = "店长")
		public String role_name;

		@ArraySchema(
				schema = @Schema(description = "规则 ID（数字或非数字 token，JSON 列原样）"),
				arraySchema = @Schema(description = "规则 ID 数组（JSON 列原样；空 → []）"))
		public List<Object> rule_ids;
	}

	@Schema(
			name = "DistributionSalespersonRoleGetEmptyArray",
			description = "空数组形态：**恒 []**（路径 id 空白/非数值/≤0 或角色不存在）")
	public static class DistributionSalespersonRoleGetEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}