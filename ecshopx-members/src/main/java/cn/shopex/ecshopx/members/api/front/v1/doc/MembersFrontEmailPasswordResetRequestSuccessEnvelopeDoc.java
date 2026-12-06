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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 重置密码请求成功信封（标准 ApiResult，front MemberEmailFrontController.requestMemberPasswordResetEmail）。
 * **防枚举**：data 恒 1 键 message=若邮箱已注册，您将收到重置邮件——无论邮箱是否注册、发送是否成功。
 * 副作用（仅邮箱已注册时）：旧未用 reset token 作废+新 token 入库（TTL 缺省 1200s）；SMTP 第三方发送。
 */
@Schema(name = "MembersFrontEmailPasswordResetRequestSuccessEnvelope")
public class MembersFrontEmailPasswordResetRequestSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "请求结果（恒 1 键，防枚举统一文案）")
	public MembersFrontEmailPasswordResetRequestDataDoc data;

	@Schema(name = "MembersFrontEmailPasswordResetRequestData")
	public static class MembersFrontEmailPasswordResetRequestDataDoc {

		@Schema(description = "固定文案（不暴露邮箱是否存在/发送是否成功）", example = "若邮箱已注册，您将收到重置邮件")
		public String message;
	}
}
