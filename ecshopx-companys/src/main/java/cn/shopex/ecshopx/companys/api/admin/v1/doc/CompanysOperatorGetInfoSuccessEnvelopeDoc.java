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
 * 仅 OpenAPI 文档；获取操作员信息成功信封，对应
 * {@code OperatorsController.getUserData} → {@code ApiResult.ok(OperatorGetUserDataService.getUserData(...))}。
 * data 按 JWT source 分两支：salesperson_workwechat → 导购信息（CompanysOperatorGetInfoSalesperson）；
 * 其余 → 账号行 + 富化（CompanysOperatorGetInfoNormal）。
 */
@Schema(name = "CompanysOperatorGetInfoSuccessEnvelope")
public class CompanysOperatorGetInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"操作员信息：JWT source=salesperson_workwechat 时为导购信息（Salesperson），否则为账号行（Normal）",
			oneOf = {
				CompanysOperatorGetInfoSalespersonDoc.class,
				CompanysOperatorGetInfoNormalDoc.class
			})
	public Object data;
}