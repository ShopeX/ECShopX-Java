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
 * 仅 OpenAPI 文档；PC 登录页设置 data（恒 4 键，全部 String，缺省空串）。
 * 来源 Redis pc_login_page:{company_id}（companysRedisTemplate）；键缺失/空串/「0」/非法 JSON/空对象 → 4 空串。
 * 归一化：logo_light/logo_dark 空白回退 logo；logo 空白回退 logo_light；非字符串值 toString。
 */
@Schema(name = "ThemePcLoginPageSettingGetRow")
public class ThemePcLoginPageSettingGetRowDoc {

	@Schema(description = "登录页 logo（空白回退 logo_light）", example = "https://example.com/light.jpg")
	public String logo;

	@Schema(description = "浅色 logo（空白回退旧版 logo）", example = "https://example.com/light.jpg")
	public String logo_light;

	@Schema(description = "深色 logo（空白回退旧版 logo）", example = "https://example.com/dark.png")
	public String logo_dark;

	@Schema(description = "登录页背景图", example = "https://example.com/bg.png")
	public String background;
}
