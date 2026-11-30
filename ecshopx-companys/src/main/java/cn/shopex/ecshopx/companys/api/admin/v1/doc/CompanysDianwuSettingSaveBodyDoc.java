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
 * 仅 OpenAPI 文档；保存店务端设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.saveDianwuSetting}（query 首个非空白值 + body 覆盖）→
 * {@code DianwuSettingRedisService.saveDianwuSetting}（仅读 dianwu_show_status，严格 Boolean.TRUE 判定）。
 */
@Schema(
		name = "CompanysDianwuSettingSaveBody",
		description =
				"保存店务端设置请求体（仅 dianwu_show_status 一键生效，其余键忽略；"
						+ "**仅 JSON 布尔 true 才开启**，字符串 \"true\"/1/缺失/null 均存 false）")
public class CompanysDianwuSettingSaveBodyDoc {

	@Schema(
			description = "店务端展示开关（可选；**严格 Boolean.TRUE.equals 判定**：仅 JSON true 开启，"
					+ "query 传入的字符串形态（\"true\"/\"1\"）与数值 1 均判 false；缺失/null 存 false）",
			example = "true")
	public Object dianwu_show_status;
}