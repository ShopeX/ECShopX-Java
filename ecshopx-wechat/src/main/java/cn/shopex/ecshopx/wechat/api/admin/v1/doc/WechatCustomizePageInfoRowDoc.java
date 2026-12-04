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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；自定义页面详情行（toCustomizePageListRow 恒 11 键：id/regionauth_id null→0）
 * + **条件语言键 4 个**（page_name/page_description/page_share_title/page_share_desc 译文非空才覆盖主字段并追加 {字段}_lang={语言:译文}；CommonLangModReadService）。
 * findById 不过滤 company（跨公司可查，代码原样）；语言公司取行 company_id。
 */
@Schema(name = "WechatCustomizePageInfoRow")
public class WechatCustomizePageInfoRowDoc {

	@Schema(description = "页面ID（null→0）", example = "31")
	public Long id;

	@Schema(description = "模板名称（译文不覆盖此字段）", example = "yykweishop")
	public String template_name;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "区域ID（null→0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "页面名称（译文命中时覆盖）", example = "活动页")
	public String page_name;

	@Schema(description = "页面描述（译文命中时覆盖）", example = "双十一活动页")
	public String page_description;

	@Schema(description = "分享标题（译文命中时覆盖，可 null）", example = "分享标题")
	public String page_share_title;

	@Schema(description = "分享描述（译文命中时覆盖，可 null）", example = "分享描述")
	public String page_share_desc;

	@Schema(description = "分享图片 URL（可 null）", example = "https://example.com/share.png")
	public String page_share_imageUrl;

	@Schema(description = "是否启用（1/0）", example = "1")
	public Integer is_open;

	@Schema(description = "页面类型", example = "normal")
	public String page_type;

	@Schema(description = "页面名称语言映射（**条件键**：译文命中才输出）", example = "{\"zh-CN\":\"活动页\"}")
	public java.util.Map<String, Object> page_name_lang;

	@Schema(description = "页面描述语言映射（条件键同上）", example = "{\"zh-CN\":\"双十一活动页\"}")
	public java.util.Map<String, Object> page_description_lang;

	@Schema(description = "分享标题语言映射（条件键同上）", example = "{\"zh-CN\":\"分享标题\"}")
	public java.util.Map<String, Object> page_share_title_lang;

	@Schema(description = "分享描述语言映射（条件键同上）", example = "{\"zh-CN\":\"分享描述\"}")
	public java.util.Map<String, Object> page_share_desc_lang;
}
