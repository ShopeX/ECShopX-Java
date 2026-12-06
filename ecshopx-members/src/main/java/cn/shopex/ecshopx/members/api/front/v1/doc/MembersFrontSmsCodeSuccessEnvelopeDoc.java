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
 * 仅 OpenAPI 文档；H5 短信码成功信封（标准 ApiResult，front MembersController.getSmsCode）。
 * 证据：{@code WxappMemberSmsCodeSendService.getSmsCode} 成功 → data 恒 1 键 message=短信发送成功。
 * **验证码明文不返回**（Redis member-{type}:company{id}:{mobile}，TTL 300s）。
 * 副作用：图形码消费（非 update 场景）；Redis 验证码/日限计数写入；短信第三方发送。
 */
@Schema(name = "MembersFrontSmsCodeSuccessEnvelope")
public class MembersFrontSmsCodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发送结果（恒 1 键）")
	public MembersFrontSmsCodeDataDoc data;

	@Schema(name = "MembersFrontSmsCodeData")
	public static class MembersFrontSmsCodeDataDoc {

		@Schema(description = "固定文案", example = "短信发送成功")
		public String message;
	}
}
