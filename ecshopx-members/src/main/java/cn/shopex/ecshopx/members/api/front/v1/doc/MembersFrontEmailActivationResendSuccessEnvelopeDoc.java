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
 * 仅 OpenAPI 文档；H5 重发激活邮件成功信封（标准 ApiResult，front MemberEmailFrontController.resendActivation）。
 * 证据：sendActivationLinkEmail 成功（频控通过 → 旧未用 token 作废 → 新 token 入库 → SMTP 发送 → 冷却写入）→
 * data 恒 1 键 message=激活邮件已发送，请查收。
 * 副作用：图形码消费（Redis 删除）；member_email_activation_token 旧未用行删除+新行插入；
 * SMTP 第三方发送；Redis 冷却（缺省 90s）与日限计数（邮箱/IP/设备）。
 */
@Schema(name = "MembersFrontEmailActivationResendSuccessEnvelope")
public class MembersFrontEmailActivationResendSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发送结果（恒 1 键）")
	public MembersFrontEmailActivationResendDataDoc data;

	@Schema(name = "MembersFrontEmailActivationResendData")
	public static class MembersFrontEmailActivationResendDataDoc {

		@Schema(description = "固定文案", example = "激活邮件已发送，请查收")
		public String message;
	}
}
