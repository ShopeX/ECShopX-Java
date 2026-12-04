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
 * 仅 OpenAPI 文档；模板展示设置信息行（复用设置行 11 键 + **条件键 tab_bar_lang**：
 * 非默认语种且语言分表 tab_bar 非宽松空时追加 {规范化语言标签:分表值}，同时 tab_bar 显示分表值；否则 tab_bar 用主表值）。
 */
@Schema(name = "ThemePagesTemplateSetInfoRow")
public class ThemePagesTemplateSetInfoRowDoc {

	@Schema(description = "设置行ID", example = "1")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "区域授权ID", example = "0")
	public Long regionauth_id;

	@Schema(description = "首页类型", example = "1")
	public Integer index_type;

	@Schema(description = "模板ID", example = "101")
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
