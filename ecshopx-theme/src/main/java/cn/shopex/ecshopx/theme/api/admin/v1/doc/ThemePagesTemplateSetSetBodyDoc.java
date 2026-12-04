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
 * 仅 OpenAPI 文档；模板展示设置请求体（**类型化 @FlexibleBody(required=false) PagesTemplateSetSetRequest DTO，9 键**，未知键忽略）。
 * 各键 body 缺失时由扁平 query 回填（数字键宽松解析非法 → null）。
 * **定位键 regionauth_id/pages_template_id（缺省 0）确定唯一设置行（upsert）**；
 * 6 个开关/类型键宽松空值（null/false/0/"0"/空串）**不更新**（新建取实体默认：index_type=1、is_enforce_sync/is_open_recommend/
 * is_open_scan_qrcode/is_open_official_account=2、is_open_wechatapp_location=1）。
 * tab_bar（JSON 字符串）：非宽松空才写；**默认语种写主表；非默认语种只写语言分表（主表保留）**；响应 tab_bar 按请求语言取分表覆盖。
 * company_id 取 Operator JWT；请求语言取 RequestLangTag。
 */
@Schema(name = "ThemePagesTemplateSetSetBody")
public class ThemePagesTemplateSetSetBodyDoc {

	@Schema(description = "区域授权ID（定位键；缺省 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "模板ID（定位键；缺省 0）", example = "101")
	public Long pages_template_id;

	@Schema(description = "首页类型（宽松空不更新；新建默认 1）", example = "1")
	public Integer index_type;

	@Schema(description = "强制同步（1/2；宽松空不更新；新建默认 2）", example = "2")
	public Integer is_enforce_sync;

	@Schema(description = "开启推荐（1/2；宽松空不更新；新建默认 2）", example = "2")
	public Integer is_open_recommend;

	@Schema(description = "开启小程序定位（1/2；宽松空不更新；新建默认 1）", example = "1")
	public Integer is_open_wechatapp_location;

	@Schema(description = "开启扫码（1/2；宽松空不更新；新建默认 2）", example = "2")
	public Integer is_open_scan_qrcode;

	@Schema(description = "开启公众号（1/2；宽松空不更新；新建默认 2）", example = "2")
	public Integer is_open_official_account;

	@Schema(description = "底部导航配置（JSON 字符串；非默认语种写语言分表）",
			example = "{\"list\":[{\"text\":\"首页\",\"pagePath\":\"/pages/index\"}]}")
	public String tab_bar;
}
