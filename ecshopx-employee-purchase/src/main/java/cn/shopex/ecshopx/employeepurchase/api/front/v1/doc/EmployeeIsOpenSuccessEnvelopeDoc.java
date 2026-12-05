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
 * 仅 OpenAPI 文档；H5 内购应用开关成功信封（标准 ApiResult）。CompanysActivationService.getApplications 当前为固定启用映射
 * （employee_purchase=Boolean.TRUE），故 is_open 恒 true；控制器保留 null→false / Boolean.parseBoolean 兜底分支。只读。
 */
@Schema(name = "EmployeeIsOpenSuccessEnvelope")
public class EmployeeIsOpenSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "开关 data（恒 1 键）")
	public EmployeeIsOpenData data;

	@Schema(name = "EmployeeIsOpenData", description = "内购应用开关")
	public static class EmployeeIsOpenData {

		@Schema(description = "内购应用是否启用（getApplications 当前固定 employee_purchase=true → **恒 true**；缺键/非法值兜底 false）", example = "true")
		public Boolean is_open;
	}
}
