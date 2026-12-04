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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；PC 登录页设置保存请求体（@FlexibleBody 类型化 DTO PcLoginPageSettingSaveRequest，4 键全可选 String，未知键忽略）。
 * JSON 与表单/query 双通道（FlexibleBodyMethodArgumentResolver：application/json → readValue；否则 parameterMap → convertValue，失败回退 Servlet 绑定）。
 * body 整体缺失（空 JSON body / 无参数）→ 422「请求体不能为空」；JSON body 非法 JSON/字段类型不匹配 → 真实 400「请求体格式错误」。
 * 归一化（SaveService.firstNonBlank）：logo_light=首个非空白(logo_light,logo)；logo_dark=首个非空白(logo_dark,logo)；logo=首个非空白(logo,logo_light)；background null→空串。
 * 副作用：Redis SET pc_login_page:{company_id}（4 键 JSON，无 TTL）。
 */
@Schema(name = "ThemePcLoginPageSettingSaveBody")
public class ThemePcLoginPageSettingSaveBodyDoc {

	@Schema(description = "旧版单 logo（light/dark 空白时回退此值；自身空白回退 logo_light）", example = "https://example.com/legacy.jpg")
	public String logo;

	@Schema(description = "浅色 logo（空白回退 logo）", example = "https://example.com/light.jpg")
	public String logo_light;

	@Schema(description = "深色 logo（空白回退 logo）", example = "https://example.com/dark.png")
	public String logo_dark;

	@Schema(description = "登录页背景图（null → 空串）", example = "https://example.com/bg.png")
	public String background;
}
