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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；自定义页 share 块（CustomizePageService.getCustomizePageInfo，**恒 11 键**，
 * 经语言分表覆盖）。仅在 **聚合模式 + page_name 含 custom_ 且解析出有效页面 ID** 时出现。
 *
 * <p>页面查无 → 嵌入 422「自定义页面不存在」。
 */
@Schema(name = "WechatFrontPageParamsShare", description = "自定义页信息（11 键）")
public class WechatFrontPageParamsShareDoc {

	@Schema(description = "自定义页 ID（null → 0）", example = "88")
	public Long id;

	@Schema(description = "模板标识", example = "default")
	public String template_name;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "区域 ID（null → 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "页面名称（语言覆盖）", example = "我的页面")
	public String page_name;

	@Schema(description = "页面描述（语言覆盖）", example = "")
	public String page_description;

	@Schema(description = "分享标题（语言覆盖）", example = "快来看看")
	public String page_share_title;

	@Schema(description = "分享描述（语言覆盖）", example = "")
	public String page_share_desc;

	@Schema(description = "分享图 URL", example = "https://cdn.example.com/share.png")
	public String page_share_imageUrl;

	@Schema(description = "是否开启（0/1）", example = "1")
	public Integer is_open;

	@Schema(description = "页面类型（normal/salesperson/my 等）", example = "my")
	public String page_type;
}
