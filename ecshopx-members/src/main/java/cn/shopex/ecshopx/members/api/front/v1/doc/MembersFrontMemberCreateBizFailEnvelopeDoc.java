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
 * 仅 OpenAPI 文档；H5 注册会员失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（WxappMemberCreatMemberService + creatMemberForH5Post）固定文案：
 * 手机号不能为空 / 手机号格式不正确 / 用户类型不能为空 / 密码不能为空 / 验证码不能为空 / 该手机号已被占用 /
 * 请确认您的信息是否正确（wxapp 标识缺失/wechat_users 未命中）/ 登录失败，手机号不在白名单内！（whitelist_tips 可配）/
 * 注册参数不完整 / 缺少默认等级。**短信验证码错误分支已注释停用**（vcode 非空即可过）。
 */
@Schema(name = "MembersFrontMemberCreateBizFailEnvelope", description = "注册会员失败（HTTP 200，data.status_code=422）")
public class MembersFrontMemberCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontMemberCreateBizFailDataDoc data;

	@Schema(name = "MembersFrontMemberCreateBizFailData")
	public static class MembersFrontMemberCreateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "该手机号已被占用")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
