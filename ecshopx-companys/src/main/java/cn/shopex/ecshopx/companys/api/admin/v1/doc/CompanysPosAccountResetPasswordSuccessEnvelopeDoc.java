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
 * 仅 OpenAPI 文档；重置POS账号密码成功信封，对应
 * {@code ApiResult.ok(PosStoreAccountPasswordService.reset(jwt, id))}（:44-54）：
 * data 恒 2 键 id + password（**新生成明文密码**，仅本次响应返回）。
 * 副作用：password_cipher 更新为可逆密文、updated 置当前秒；
 * 生成/加密失败 → 422「密码生成失败请重试」（不覆盖原密文）。
 */
@Schema(name = "CompanysPosAccountResetPasswordSuccessEnvelope")
public class CompanysPosAccountResetPasswordSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "重置结果（恒 2 键）")
	public CompanysPosAccountResetPasswordDataDoc data;

	@Schema(name = "CompanysPosAccountResetPasswordData")
	public static class CompanysPosAccountResetPasswordDataDoc {

		@Schema(description = "POS账号自增 id", example = "1")
		public Long id;

		@Schema(description = "新生成的明文密码（仅本次响应返回，请妥善保存；库中存可逆密文）", example = "Xk9mP2qL")
		public String password;
	}
}