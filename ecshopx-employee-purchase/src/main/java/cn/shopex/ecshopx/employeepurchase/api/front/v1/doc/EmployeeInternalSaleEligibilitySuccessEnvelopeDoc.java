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
 * 仅 OpenAPI 文档；H5 内购资格成功信封（标准 ApiResult）。InternalSaleEligibilityService：活动存在+企业参与校验后，
 * 先查 employees（company+enterprise+user，disabled=false）→ employee；否则 relatives（+activity）→ relative；否则 none。
 * 不校验活动 status/时间窗。只读。
 */
@Schema(name = "EmployeeInternalSaleEligibilitySuccessEnvelope")
public class EmployeeInternalSaleEligibilitySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "资格 data（恒 2 键）")
	public EmployeeInternalSaleEligibilityData data;

	@Schema(name = "EmployeeInternalSaleEligibilityData", description = "内购资格（员工优先，其次亲友，否则 none）")
	public static class EmployeeInternalSaleEligibilityData {

		@Schema(description = "是否有内购资格（0/1；eligible_as≠none → 1）", example = "1")
		public Integer internal_sale_eligible;

		@Schema(description = "资格身份（employee=在企员工未禁用；relative=该活动亲友未禁用；none=两者皆非）", example = "employee",
				allowableValues = {"employee", "relative", "none"})
		public String eligible_as;
	}
}
