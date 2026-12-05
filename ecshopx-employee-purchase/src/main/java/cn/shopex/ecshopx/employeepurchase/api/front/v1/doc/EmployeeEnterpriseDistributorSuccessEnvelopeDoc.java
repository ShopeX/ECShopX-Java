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
 * 仅 OpenAPI 文档；企业绑定店铺成功信封（标准 ApiResult）。FrontEnterpriseListService.getEnterpriseDistributorForUser：
 * 企业行（company+id）不存在 → 422 获取企业失败；distributor_id null/0 → {0,""}；否则 DistributorInfoResolveService.resolveStoreDetail
 * （请求语种）命中 → 行 distributor_id/name；未命中 → {原值,""}。只读。
 */
@Schema(name = "EmployeeEnterpriseDistributorSuccessEnvelope")
public class EmployeeEnterpriseDistributorSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "企业店铺 data（恒 2 键）")
	public EmployeeEnterpriseDistributorData data;

	@Schema(name = "EmployeeEnterpriseDistributorData", description = "企业绑定店铺（无绑定 → 0/空串）")
	public static class EmployeeEnterpriseDistributorData {

		@Schema(description = "店铺 id（企业 distributor_id null/0 → 0；解析行 distributor_id 优先，回落原值）", example = "0")
		public Long distributor_id;

		@Schema(description = "店铺名（无绑定/解析失败 → 空串；解析行 name）", example = "")
		public String distributor_name;
	}
}
