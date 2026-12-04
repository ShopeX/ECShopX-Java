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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；直连绑定请求体（@FlexibleBody(required=false) Map；query/表单参数与 body 恒合并，body 覆盖）。6 键，未知键忽略。
 * bind_type 必填仅 miniprogram/offiaccount（否则 422「您传入的绑定小程序或者公众号类型有误！」）。
 * offiaccount 必填：nick_name/appid/appsecret（「请输入公众号名称/appid/appsecret」）；miniprogram 另必填 template_name（「请选择小程序模板」，其余文案为小程序）。
 * signature 可选（null→null 存空串；trim）。占用/第三方授权历史/换绑冲突/会员授权冲突见失败文案清单。
 */
@Schema(name = "WechatDirectBindBody")
public class WechatDirectBindBodyDoc {

	@Schema(description = "绑定类型（必填：miniprogram 小程序 / offiaccount 公众号）", requiredMode = Schema.RequiredMode.REQUIRED, example = "miniprogram")
	public String bind_type;

	@Schema(description = "小程序模板名（miniprogram 必填；空白 → 422「请选择小程序模板」）", example = "default")
	public String template_name;

	@Schema(description = "帐号名称（必填 trim；空白 → 422「请输入小程序名称」/「请输入公众号名称」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例小程序")
	public String nick_name;

	@Schema(description = "appid（必填 trim；空白 → 422「请输入小程序appid」/「请输入公众号appid」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx1234567890abcdef")
	public String authorizer_appid;

	@Schema(description = "appsecret（必填 trim；空白 → 422「请输入小程序appsecret」/「请输入公众号appsecret」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "demo-appsecret")
	public String authorizer_appsecret;

	@Schema(description = "账号介绍（可选；null → 存空串）", example = "示例小程序介绍")
	public String signature;
}
