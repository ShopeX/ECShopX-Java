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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加企业员工请求体（{@code @FlexibleBody Map}，EmployeeController:122-135 →
 * EmployeeCreateService.create:48-89）。name 必填（空白 → 422「姓名必填」）；enterprise_id 必填（企业不存在 → 422「企业不存在」；未开启员工校验 → 422「该企业不需要添加员工」）。
 * mobile/account/email/auth_code 按企业 authType 分支校验（qr_code/mobile → mobile；email → email；account → account+auth_code）；member_mobile/disabled 可选。
 * company_id/distributor_id/operator_id 由 JWT 注入（非用户请求体字段）。
 */
@Schema(name = "EmployeeCreateBody")
public class EmployeeCreateBodyDoc {

	@Schema(description = "姓名（必填；空白 → 422「姓名必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
	public String name;

	@Schema(description = "企业 ID（必填；不存在 → 422「企业不存在」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Long enterprise_id;

	@Schema(description = "手机号（authType=qr_code/mobile 时必填且须合法，重复 → 422「手机号已经存在」）", nullable = true, example = "13800000000")
	public String mobile;

	@Schema(description = "账号（authType=account 时必填，重复 → 422「账号已经存在」）", nullable = true, example = "zhangsan")
	public String account;

	@Schema(description = "邮箱（authType=email 时必填且须合法，重复 → 422「邮箱已经存在」）", nullable = true, example = "zhangsan@example.com")
	public String email;

	@Schema(description = "密码（authType=account 时必填；缺/空 → 422「请填写账号密码」）", nullable = true, example = "******")
	public String auth_code;

	@Schema(description = "会员手机号（可选）", nullable = true, example = "13800000000")
	public String member_mobile;

	@Schema(description = "是否禁用（可选；1/true 禁用，0/false 启用）", nullable = true, example = "false")
	public Boolean disabled;
}