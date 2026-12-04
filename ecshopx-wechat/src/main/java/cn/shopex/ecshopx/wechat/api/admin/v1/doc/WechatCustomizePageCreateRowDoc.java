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
 * 仅 OpenAPI 文档；增加自定义页面成功行（恒 11 键）。
 */
@Schema(name = "WechatCustomizePageCreateRow")
public class WechatCustomizePageCreateRowDoc {

	@Schema(description = "页面ID", example = "31")
	public Long id;

	@Schema(description = "模板名称", example = "yykweishop")
	public String template_name;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "区域ID（可 null）", example = "0")
	public Long regionauth_id;

	@Schema(description = "页面名称", example = "活动页")
	public String page_name;

	@Schema(description = "页面描述", example = "双十一活动页")
	public String page_description;

	@Schema(description = "分享标题（可 null）", example = "分享标题")
	public String page_share_title;

	@Schema(description = "分享描述（可 null）", example = "分享描述")
	public String page_share_desc;

	@Schema(description = "分享图片 URL（可 null）", example = "https://example.com/share.png")
	public String page_share_imageUrl;

	@Schema(description = "是否启用（1/0）", example = "1")
	public Integer is_open;

	@Schema(description = "页面类型", example = "normal")
	public String page_type;
}
