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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；模板页场景明细 variables 元素（库内 JSON 数组解析；键证据来自
 * docker/ecshopx.sql aliyunsms_scene 种子行，如 {"var_name":"code","var_title":"验证码","rule":"numberCaptcha"}）。
 */
@Schema(name = "AliyunsmsSceneVariable", description = "模板变量（var_name/var_title/rule）")
public class AliyunsmsSceneVariableDoc {

	@Schema(description = "变量名（模板占位符标识）", example = "code")
	public String var_name;

	@Schema(description = "变量显示名", example = "验证码")
	public String var_title;

	@Schema(
			description = "变量校验规则（种子值：numberCaptcha/time/money/other_number2/pick_up_code/others/phone_number2 等）",
			example = "numberCaptcha")
	public String rule;
}