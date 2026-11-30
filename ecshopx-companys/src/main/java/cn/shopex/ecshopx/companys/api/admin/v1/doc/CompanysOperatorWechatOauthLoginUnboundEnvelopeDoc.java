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
 * 仅 OpenAPI 文档；微信 oauth 登录「未绑定」成功信封（HTTP 200，code=200），对应
 * {@code WechatOauthLoginUnbound} 分支：data 恒 6 键（status=unbound）。
 * 同时服务端写 Redis bind:wechat:{cid}:{appid}:{openid}:{unionid}=md5(code+random5)（TTL 300s），
 * 供后续 bind_mobile / bind_account 流程校验（check_token 不在本响应中返回）。
 */
@Schema(name = "CompanysOperatorWechatOauthLoginUnboundEnvelope")
public class CompanysOperatorWechatOauthLoginUnboundEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "未绑定结果（恒 6 键，CompanysOperatorWechatOauthLoginUnboundData）")
	public CompanysOperatorWechatOauthLoginUnboundDataDoc data;

	@Schema(name = "CompanysOperatorWechatOauthLoginUnboundData")
	public static class CompanysOperatorWechatOauthLoginUnboundDataDoc {

		@Schema(description = "登录结果标记，本形态固定 unbound（微信身份未绑定运营账号，需走绑定流程）", example = "unbound")
		public String status;

		@Schema(description = "租户 ID（String.valueOf(long)，入参 company_id 解析值）", example = "100")
		public String company_id;

		@Schema(description = "公众号 appid（authorized 取 authorizerAppid / direct 取 app_id）", example = "wx123")
		public String app_id;

		@Schema(description = "应用类型，固定 wx", example = "wx")
		public String app_type;

		@Schema(description = "微信 openid（sns/userinfo 返回，已 trim）", example = "oABC123")
		public String openid;

		@Schema(description = "微信 unionid（sns/userinfo 返回，已 trim；未返回时为空串）", example = "uABC123")
		public String unionid;
	}
}