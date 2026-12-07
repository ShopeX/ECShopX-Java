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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；C 端模板设置信息成功信封（**标准 ApiResult**，theme front
 * PagesTemplateController.setInfo → PagesTemplateSetGetInfoService.setInfo）。
 *
 * <p>按 (company_id, regionauth_id, **pages_template_id=0**) 查公司级设置行：
 * 命中 → **11 键对象 + 条件键 tab_bar_lang**；查无 → **空数组 []**（仍成功）。
 *
 * <p>tab_bar：默认语种取主表；非默认语种且语言分表值非宽松空时用分表值，
 * 并追加 tab_bar_lang = {规范化语言标签: 分表值}。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读）。
 */
@Schema(
		name = "ThemeFrontPagesTemplateSetInfoSuccessEnvelope",
		description = "模板设置信息成功信封（标准 ApiResult；data 为 11 键对象或空数组 []）")
public class ThemeFrontPagesTemplateSetInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "设置行（命中 → 11 键 + 条件 tab_bar_lang；查无 → **空数组 []**）",
			oneOf = {ThemeFrontPagesTemplateSetInfoDataDoc.class, List.class})
	public Object data;

	@Schema(
			name = "ThemeFrontPagesTemplateSetInfoData",
			description = "模板设置行（11 键 + 条件键 tab_bar_lang；null 字段省略）")
	public static class ThemeFrontPagesTemplateSetInfoDataDoc {

		@Schema(description = "设置行ID", example = "1")
		public Long id;

		@Schema(description = "公司ID", example = "1")
		public Long company_id;

		@Schema(description = "区域授权 ID（与请求 regionauth_id 精确相等）", example = "0")
		public Long regionauth_id;

		@Schema(description = "首页类型", example = "1")
		public Integer index_type;

		@Schema(description = "模板 ID（**本端点恒 0**：只查 pages_template_id=0 的公司级设置行）", example = "0")
		public Long pages_template_id;

		@Schema(description = "强制同步", example = "2")
		public Integer is_enforce_sync;

		@Schema(description = "开启推荐", example = "2")
		public Integer is_open_recommend;

		@Schema(description = "开启小程序定位", example = "1")
		public Integer is_open_wechatapp_location;

		@Schema(description = "开启扫码", example = "2")
		public Integer is_open_scan_qrcode;

		@Schema(description = "底部导航配置（非默认语种分表值优先；可 null）",
				example = "{\"list\":[{\"text\":\"首页\",\"pagePath\":\"/pages/index\"}]}")
		public String tab_bar;

		@Schema(description = "底部导航语言映射（**条件键**：非默认语种分表命中时 {语言标签:值}）",
				example = "{\"en-US\":\"{\\\"list\\\":[]}\"}")
		public java.util.Map<String, Object> tab_bar_lang;

		@Schema(description = "开启公众号", example = "2")
		public Integer is_open_official_account;
	}
}
