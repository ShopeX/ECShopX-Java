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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；PC 登录页设置成功信封（**标准 ApiResult**，theme front
 * PcTemplateController.getLoginPageSetting → PcLoginPageSettingGetService.getLoginPageSetting）。
 *
 * <p>数据源 **Redis pc_login_page:{company_id}**；键缺失/空串/字面 "0"/非法 JSON → 默认四键空串。
 *
 * <p>**归一规则**：logo_light 空则取 logo；logo_dark 空则取 logo；logo 空则取 logo_light；
 * 所有值 null → 空串。**data 恒 4 键**（服务层空 Map 时控制器转 []，但本服务恒返回四键，故实际不出现空数组）。
 *
 * <p>副作用：无（只读 Redis）。
 */
@Schema(
		name = "ThemeFrontPcLoginPageSettingSuccessEnvelope",
		description = "PC 登录页设置成功信封（标准 ApiResult；data 恒 4 键，缺省全空串）")
public class ThemeFrontPcLoginPageSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "登录页设置（恒 4 键；控制器对空 Map 会转 []，本服务不产生空 Map）",
			oneOf = {ThemeFrontPcLoginPageSettingDataDoc.class, List.class})
	public Object data;

	@Schema(name = "ThemeFrontPcLoginPageSettingData", description = "PC 登录页设置（4 键，均可为空串）")
	public static class ThemeFrontPcLoginPageSettingDataDoc {

		@Schema(description = "通用 logo（**为空时回落 logo_light**）", example = "https://cdn.example.com/logo.png")
		public String logo;

		@Schema(description = "浅色主题 logo（**为空时回落 logo**）", example = "https://cdn.example.com/logo-light.png")
		public String logo_light;

		@Schema(description = "深色主题 logo（**为空时回落 logo**）", example = "https://cdn.example.com/logo-dark.png")
		public String logo_dark;

		@Schema(description = "登录页背景图（null → 空串）", example = "https://cdn.example.com/login-bg.jpg")
		public String background;
	}
}
