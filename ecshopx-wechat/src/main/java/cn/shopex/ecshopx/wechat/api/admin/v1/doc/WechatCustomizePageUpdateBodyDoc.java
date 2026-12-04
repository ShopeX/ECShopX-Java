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
 * 仅 OpenAPI 文档；更新自定义页面请求体（@FlexibleBody(required=false) Map；**白名单 8 键 + page_type 单独读取**；body containsKey 优先含 null，否则 query/表单参数）。
 * 非 null 才更新：template_name/page_name/page_description/page_share_title/desc/imageUrl（String.valueOf 原样不 trim）；regionauth_id 须整数（否则 422「regionauth_id 格式不正确」）。
 * is_open：缺省/null → true；false/0/「false」「0」→ false（**恒写 is_open**）。page_type：非空白才用于 my 冲突判定（**不写库**，行 page_type 保持原值）。
 * my+开启（当前未启用）同模板他行已启用 → 200 成功信封内 {status:false,message:已经有启用的模版,status_code:422}。
 */
@Schema(name = "WechatCustomizePageUpdateBody")
public class WechatCustomizePageUpdateBodyDoc {

	@Schema(description = "模板名称（非 null 才更新，原样不 trim）", example = "yykweishop")
	public String template_name;

	@Schema(description = "页面名称（非 null 才更新）", example = "活动页（改）")
	public String page_name;

	@Schema(description = "页面描述（非 null 才更新）", example = "改版活动页")
	public String page_description;

	@Schema(description = "分享标题（非 null 才更新）", example = "分享标题")
	public String page_share_title;

	@Schema(description = "分享描述（非 null 才更新）", example = "分享描述")
	public String page_share_desc;

	@Schema(description = "分享图片 URL（非 null 才更新）", example = "https://example.com/share.png")
	public String page_share_imageUrl;

	@Schema(description = "是否启用（缺省 true；false/0/「false」「0」→ false；恒写）", example = "1")
	public Object is_open;

	@Schema(description = "区域ID（非 null 须整数）", example = "0")
	public Object regionauth_id;

	@Schema(description = "页面类型（仅用于 my 冲突判定，**不写库**；空白回退当前行值）", example = "my")
	public Object page_type;
}
