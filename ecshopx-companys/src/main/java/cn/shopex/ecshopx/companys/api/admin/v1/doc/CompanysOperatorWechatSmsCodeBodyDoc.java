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
 * 仅 OpenAPI 文档；发送手机短信验证码请求体（微信绑定流程），对应
 * {@code OperatorWechatBindSmsCodeService.sendWechatBindSmsCode} 实际读取的 2 键。
 * company_id 不是入参：由 mobile 命中的 distributor operators 行带出。
 * POST 双通道：query 与 JSON body 等价合并（body 覆盖同名 query 键）。
 */
@Schema(
		name = "CompanysOperatorWechatSmsCodeBody",
		description = "发送手机短信验证码请求体（mobile 必填；type 可选缺省 login；"
			+ "@FlexibleBody(required=false)，可纯 query 传参；query 与 body 同名键 body 优先）")
public class CompanysOperatorWechatSmsCodeBodyDoc {

	@Schema(description = "手机号（必填；trim 后须匹配 ^1\\d{10}$，否则「手机号码错误」status_code=422；"
			+ "须命中 operator_type=distributor 的 operators 行，否则「该手机号尚未关联云店账号」；"
			+ "已在 distributor_wechat_rel 绑定则「该手机号已在店务端绑定」）",
			example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
	public String mobile;

	@Schema(description = "短信验证类型（可选；null/空白缺省 login，trim 后仅允许 login，"
			+ "否则「错误的短信验证类型」status_code=422）",
			example = "login", defaultValue = "login", allowableValues = {"login"})
	public String type;
}