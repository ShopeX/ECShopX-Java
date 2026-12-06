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
 * 仅 OpenAPI 文档；H5 手机重置密码入参（front MembersController.resetMemberPassword，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin；mobile 经 coerceH5MobileInput 归一。
 * 读取键：mobile（必填；claims.user_id >0 时按 JWT 定位会员、mobile 仅日志语义，否则按 mobile 加密查重定位）、
 * password（必填；字母数字 6–16 位）、vcode（forgot_password 场景短信码；**已登录分支 Redis key 用 DB 加密 mobile 原样拼接**）、
 * api_from（="wechat" 时忽略入参密码，改存随机 10 位密码——但入参校验仍先行）。
 */
@Schema(name = "MembersFrontResetPasswordBody", description = "手机重置密码入参（mobile/password/vcode 必填；api_from 可选）")
public class MembersFrontResetPasswordBodyDoc {

	@Schema(description = "手机号（必填；缺失 → 400 手机号必填！；匿名分支按加密查重定位会员，未注册 → 422 该手机号还没有注册；已登录分支按 claims.user_id 定位）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
	public Object mobile;

	@Schema(description = "新密码（必填；缺失 → 400 密码必填！；非字母数字 → 400 密码只能是字母和数字的组合！；长度非 6–16 → 400 密码长度6～16个字符之间！）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "abc12345")
	public String password;

	@Schema(description = "短信验证码（必填；forgot_password 场景 Redis member-forgot_password:company{id}:{phone} 精确匹配，命中删除一次性；"
			+ "缺失 → 422 验证码必填；不匹配 → 422 短信验证码错误；已登录分支 phone 为 DB 加密 mobile 原串）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
	public String vcode;

	@Schema(description = "来源标记（可选；=\"wechat\" 时实际存随机 10 位密码（入参 password 仍须通过校验）；其他值存入参密码）",
			example = "h5app")
	public String api_from;
}
