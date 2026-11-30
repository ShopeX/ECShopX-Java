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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改门店角色成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributorSalespersonRoleController:296-298）。data 为更新后角色行（恒 4 键，复用 {@code DistributionSalespersonRoleGetRow}）。
 * 副作用（{@code DistributorSalesmanRoleWriteService.updateRole}）：按 company_id + salesman_role_id 命中后更新 role_name/rule_ids；
 * 角色不存在 → ResourceException「未查询到更新数据」/en「No update data found」（200 嵌入 422）；rule_ids 序列化失败 →「rule_ids 数据异常」。
 */
@Schema(name = "DistributionSalespersonRoleUpdateSuccessEnvelope")
public class DistributionSalespersonRoleUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "更新后角色行（恒 4 键）",
			implementation = DistributionSalespersonRoleGetSuccessEnvelopeDoc.DistributionSalespersonRoleGetRowDoc.class)
	public DistributionSalespersonRoleGetSuccessEnvelopeDoc.DistributionSalespersonRoleGetRowDoc data;
}