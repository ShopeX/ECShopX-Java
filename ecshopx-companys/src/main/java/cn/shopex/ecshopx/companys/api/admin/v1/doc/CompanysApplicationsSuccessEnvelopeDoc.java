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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取授权应用成功信封，对应
 * {@code ApiResult.ok(CompanysActivationService.getApplications())}：
 * data 恒 6 个布尔开关（当前实现固定全 true，未接许可证数据源）。
 */
@Schema(name = "CompanysApplicationsSuccessEnvelope")
public class CompanysApplicationsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "授权应用开关（6 键，当前实现固定全 true）")
	public CompanysApplicationsDataDoc data;

	@Schema(name = "CompanysApplicationsData")
	public static class CompanysApplicationsDataDoc {

		@Schema(description = "移动收银台（固定 true）", example = "true")
		public Boolean mobile_cashier;

		@Schema(description = "Adapay 支付（固定 true）", example = "true")
		public Boolean adapay;

		@Schema(description = "积分商城（固定 true）", example = "true")
		public Boolean pointsmall;

		@Schema(description = "营销中心（固定 true）", example = "true")
		public Boolean marketing_center;

		@Schema(description = "员工购（固定 true）", example = "true")
		public Boolean employee_purchase;

		@Schema(description = "秒杀（固定 true）", example = "true")
		public Boolean seckill;
	}
}