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
 * 仅 OpenAPI 文档；重置密码成功信封，对应
 * {@code ApiResult.ok(Map.of("message", "密码修改成功，请重新登录"))}：data 恒 1 键 message（固定文案）。
 */
@Schema(name = "CompanysOperatorResetPasswordSuccessEnvelope")
public class CompanysOperatorResetPasswordSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "重置结果（恒 1 键，CompanysOperatorResetPasswordData）")
	public CompanysOperatorResetPasswordDataDoc data;

	@Schema(name = "CompanysOperatorResetPasswordData")
	public static class CompanysOperatorResetPasswordDataDoc {

		@Schema(description = "结果文案，固定「密码修改成功，请重新登录」", example = "密码修改成功，请重新登录")
		public String message;
	}
}