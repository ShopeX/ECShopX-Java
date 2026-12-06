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
 * 仅 OpenAPI 文档；H5 短信码业务失败信封（**HTTP 仍 200**，双路径）：
 * BadRequestException → 方法级 DINGO_400 → {"data":{message,status_code:400}}——
 * 请输入图片验证码token / 请输入图片验证码 / 手机号码错误（MemberChinaMobileValidator）；
 * ResourceException → MembersFrontV1ExceptionAdvice → {"data":{message,status_code:422}}——
 * 手机验证码类型错误（type 非枚举）/ 该手机号已注册（sign 且非导入会员）/ 该手机号未注册（forgot_password）/
 * 图片验证码错误 / 该账号已绑定手机号（sign 百度关联）/ 验证码发送过多（日限缺省 5）/ 短信发送失败；
 * **特例嵌入 403**：update 场景手机号空或非 ^1\d{10}$ → ResourceException("登录有误,请重新登录",403) →
 * {"data":{message:登录有误,请重新登录,status_code:403}}（HTTP 仍 200）。
 * 鉴权面公开：拦截器租户解析失败 → 真实 401。
 */
@Schema(
		name = "MembersFrontSmsCodeBizFailEnvelope",
		description = "短信码业务失败信封（HTTP 200，data.status_code=400/422/403）")
public class MembersFrontSmsCodeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontSmsCodeBizFailDataDoc data;

	@Schema(name = "MembersFrontSmsCodeBizFailData")
	public static class MembersFrontSmsCodeBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举：400 图形码/手机号格式 3 条；422 场景/注册态/频控 7 条；403 update 特例）", example = "图片验证码错误")
		public String message;

		@Schema(description = "嵌入状态码（HTTP 仍为 200）：400 参数 / 422 业务 / 403 update 手机号特例", example = "422")
		public Integer status_code;
	}
}
