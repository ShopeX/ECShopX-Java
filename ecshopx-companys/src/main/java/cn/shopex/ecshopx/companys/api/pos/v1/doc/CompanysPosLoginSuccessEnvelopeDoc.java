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

package cn.shopex.ecshopx.companys.api.pos.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；POS 账号登录成功信封（**标准 ApiResult**，companys pos
 * PosAuthController.login → PosAuthService.login）。
 *
 * <p>data 恒 **8 键**（写入顺序：token/id/employee_no/name/role/company_id/distributor_id/status）。
 * **不含 mobile/email/password_cipher/created/updated**。
 *
 * <p>token 为**独立 POS JWT**（claims.token_kind=pos，含 pos_store_account_id、employee_id=员工号），
 * 后续 POS 接口用 {@code Authorization: Bearer {token}}。
 *
 * <p>name 为 null 时输出空串；status 登录成功时**恒 enabled**。
 *
 * <p>副作用：**签发并登记 POS JWT**（PosJwtIssuerPort.issueToken）；只读账号表与门店表。
 */
@Schema(
		name = "CompanysPosLoginSuccessEnvelope",
		description = "POS 登录成功信封（标准 ApiResult；data 恒 8 键）")
public class CompanysPosLoginSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登录结果（恒 8 键）")
	public CompanysPosLoginDataDoc data;

	@Schema(name = "CompanysPosLoginData", description = "POS 登录结果（8 键）")
	public static class CompanysPosLoginDataDoc {

		@Schema(
				description = "POS 专用 JWT（后续 POS 接口 Authorization: Bearer {token}）",
				example = "eyJhbGciOiJIUzI1NiJ9.eyJ0b2tlbl9raW5kIjoicG9zIn0.signature")
		public String token;

		@Schema(description = "POS 账号主键 id", example = "12")
		public Long id;

		@Schema(description = "员工号（库中原值，全局唯一）", example = "A01")
		public String employee_no;

		@Schema(description = "姓名（**null 时输出空串**）", example = "张三")
		public String name;

		@Schema(
				description = "角色",
				example = "clerk",
				allowableValues = {"store_manager", "supervisor", "clerk"})
		public String role;

		@Schema(description = "公司 ID（登录要求 > 0）", example = "38")
		public Long company_id;

		@Schema(description = "归属门店 distributor_id（登录要求 > 0）", example = "1024")
		public Long distributor_id;

		@Schema(description = "账号状态（**登录成功恒 enabled**）", example = "enabled")
		public String status;
	}
}