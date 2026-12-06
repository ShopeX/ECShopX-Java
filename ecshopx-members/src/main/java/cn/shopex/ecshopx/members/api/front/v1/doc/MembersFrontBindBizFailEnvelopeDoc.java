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
 * 仅 OpenAPI 文档；H5 绑定会员业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice.handleResourceException：
 * ResourceException 无 fieldErrors/embedded 码 → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据）：
 * validateParams：手机号必填！ / 手机号格式有误！ / 参数有误！（union_id 空） / 短信验证码必填！ /
 * validation.alpha_num / validation.digits_between（密码双正则）；
 * 微信分支（WxappMemberBindTxService.bindInTransaction）：短信验证码错误 / 用户的微信信息有误！ / 用户名或密码错误 / 未知错误！；
 * 社交分支（bindSocialMember）：短信验证码错误！ / 账号或密码错误；
 * 新建会员（MemberAccountService.createMemberForWxappBind / creatMemberForH5Post）：缺少默认等级；
 * JWT 签发 JOSEException（WxappMemberBindFacade）：未知错误！。
 * 拦截器/系统级失败不走本信封：租户解析失败 → 真实 401（MembersFrontUnauthorizedDingoEnvelope）；
 * 未处理异常 → 500（CompanysServerErrorEnvelope）。
 */
@Schema(
		name = "MembersFrontBindBizFailEnvelope",
		description = "绑定会员业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontBindBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontBindBizFailDataDoc data;

	@Schema(name = "MembersFrontBindBizFailData")
	public static class MembersFrontBindBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "短信验证码错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
