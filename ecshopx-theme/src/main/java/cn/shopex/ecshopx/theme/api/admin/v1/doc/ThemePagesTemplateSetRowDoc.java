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
 * 仅 OpenAPI 文档；模板展示设置行（PagesTemplateSetRowMapper，**保存响应恒 11 键**（null 字段省略；保存路径 merged 全字段非 null 除 tab_bar）；
 * tab_bar 恒有（可 null）；**tab_bar_lang 为条件键**（仅 getInfo 语言分表命中时，保存响应不含））。
 */
@Schema(name = "ThemePagesTemplateSetRow")
public class ThemePagesTemplateSetRowDoc {

	@Schema(description = "设置行ID", example = "1")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "区域授权ID", example = "0")
	public Long regionauth_id;

	@Schema(description = "首页类型（默认 1）", example = "1")
	public Integer index_type;

	@Schema(description = "模板ID", example = "101")
	public Long pages_template_id;

	@Schema(description = "强制同步（默认 2）", example = "2")
	public Integer is_enforce_sync;

	@Schema(description = "开启推荐（默认 2）", example = "2")
	public Integer is_open_recommend;

	@Schema(description = "开启小程序定位（默认 1）", example = "1")
	public Integer is_open_wechatapp_location;

	@Schema(description = "开启扫码（默认 2）", example = "2")
	public Integer is_open_scan_qrcode;

	@Schema(description = "底部导航配置（JSON 字符串；按请求语言分表覆盖；可 null）",
			example = "{\"list\":[{\"text\":\"首页\",\"pagePath\":\"/pages/index\"}]}")
	public String tab_bar;

	@Schema(description = "开启公众号（默认 2）", example = "2")
	public Integer is_open_official_account;
}
