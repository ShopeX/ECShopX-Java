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
 * 仅 OpenAPI 文档；企业微信 oauth 登录「未绑定」成功信封（HTTP 200，code=200），对应
 * {@code WorkWechatOauthLoginUnbound} 分支：data 恒 5 键（status=unbound，token 空串）。
 * check_token=md5(code+random5) 返回给前端，同时写 Redis bind:workwechat:{cid}:{workUserid}（TTL 300s），
 * 供后续 bind_mobile 流程校验。
 */
@Schema(name = "CompanysOperatorWorkwechatOauthLoginUnboundEnvelope")
public class CompanysOperatorWorkwechatOauthLoginUnboundEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "未绑定结果（恒 5 键，CompanysOperatorWorkwechatOauthLoginUnboundData）")
	public CompanysOperatorWorkwechatOauthLoginUnboundDataDoc data;

	@Schema(name = "CompanysOperatorWorkwechatOauthLoginUnboundData")
	public static class CompanysOperatorWorkwechatOauthLoginUnboundDataDoc {

		@Schema(description = "登录结果标记，本形态固定 unbound（企业微信身份未绑定运营账号，需走 bind_mobile）", example = "unbound")
		public String status;

		@Schema(description = "本形态固定空串（与 success 形态键位对齐）", example = "")
		public String token;

		@Schema(description = "租户 ID（String.valueOf(long)，入参 company_id 解析值）", example = "100")
		public String company_id;

		@Schema(description = "企业微信成员 userid（oauth getuserinfo 返回）", example = "ZhangSan")
		public String work_userid;

		@Schema(description = "重绑定校验 token（md5(code+random5)，32 位十六进制；TTL 300s，bind_mobile 必传）",
				example = "a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6")
		public String check_token;
	}
}