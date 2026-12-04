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
 * 仅 OpenAPI 文档；自定义页面列表行（11 恒有键 + regionauth_name 恒有（非空列表时）+ 4 条件语言键 + category 条件 2 键）。
 * 语言覆盖字段 page_name/page_description/page_share_title/page_share_desc（译文命中覆盖并追加 {字段}_lang）。
 * page_type=category 时命中绑定分类的行追加 category_id/category_name（一级分类，主类目属性随产品模型）。
 */
@Schema(name = "WechatCustomizePageListRow")
public class WechatCustomizePageListRowDoc {

	@Schema(description = "页面ID（null→0）", example = "31")
	public Long id;

	@Schema(description = "模板名称", example = "yykweishop")
	public String template_name;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "区域ID（null→0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "页面名称（译文命中时覆盖）", example = "活动页")
	public String page_name;

	@Schema(description = "页面描述（译文命中时覆盖）", example = "双十一活动页")
	public String page_description;

	@Schema(description = "分享标题（译文命中时覆盖，可 null）")
	public String page_share_title;

	@Schema(description = "分享描述（译文命中时覆盖，可 null）")
	public String page_share_desc;

	@Schema(description = "分享图片 URL（可 null）")
	public String page_share_imageUrl;

	@Schema(description = "是否启用（1/0）", example = "1")
	public Integer is_open;

	@Schema(description = "页面类型", example = "normal")
	public String page_type;

	@Schema(description = "区域名称（非空列表恒追加；无匹配空串）", example = "")
	public String regionauth_name;

	@Schema(description = "绑定分类ID（**条件键**：page_type=category 且命中绑定才输出）", example = "5")
	public Object category_id;

	@Schema(description = "绑定分类名称（条件键同上）", example = "示例分类")
	public Object category_name;

	@Schema(description = "页面名称语言映射（条件键：译文命中）", example = "{\"zh-CN\":\"活动页\"}")
	public java.util.Map<String, Object> page_name_lang;

	@Schema(description = "页面描述语言映射（条件键同上）")
	public java.util.Map<String, Object> page_description_lang;

	@Schema(description = "分享标题语言映射（条件键同上）")
	public java.util.Map<String, Object> page_share_title_lang;

	@Schema(description = "分享描述语言映射（条件键同上）")
	public java.util.Map<String, Object> page_share_desc_lang;
}
