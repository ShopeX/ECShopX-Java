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
 * 仅 OpenAPI 文档；员工认证 JSON 请求体（@FlexibleBody required=false Map，读取的固定键）。证据：EmployeeController.authentication + EmployeeAuthenticationService.doAuthenticate。mobile 值为字面 member_mobile 时被 claims.mobile 替换；company_id/user_id/member_mobile 由服务端覆写（客户端传入无效）。
 */
@Schema(name = "EmployeeAuthBody")
public class EmployeeAuthBodyDoc {

	@Schema(description = "企业 id（必填正 Long；缺失/非法/≤0 → 422 企业ID必填）", example = "2")
	public String enterprise_id;

	@Schema(description = "认证方式（必填；须与企业 auth_type 一致否则 422 企业不存在；mobile/account → employee_id 必填；email → email 必填；qr_code → mobile 必填）", example = "mobile")
	public String auth_type;

	@Schema(description = "员工行 id（auth_type=mobile/account 必填；企业开启员工校验时正 Long 定位预置员工行）", example = "8")
	public String employee_id;

	@Schema(description = "邮箱（auth_type=email 必填；URL 解码后落库，非法编码 → 400 请填写正确的邮箱）", example = "staff@example.com")
	public String email;

	@Schema(description = "手机号（auth_type=qr_code 必填；字面 member_mobile → claims.mobile 替换）", example = "13800138000")
	public String mobile;

	@Schema(description = "活动 id（可选正 Long；存在则写员工绑定行为日志 bind_channel=auth_type）", example = "5")
	public String activity_id;
}
