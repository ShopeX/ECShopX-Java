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
 * 仅 OpenAPI 文档；增加自定义页面请求体（@FlexibleBody(required=false) Map；**白名单 9 键**：body containsKey 优先（含 null），否则 query/表单参数；未知键忽略）。
 * template_name/page_name/page_description trim 必填（422「模版名称不能为空」/「自定义页面名称不能为空」/「页面描述不能为空」）。
 * page_type：null/0/空/「0」→ normal；仅 normal/salesperson/category/my/task_share/enterprise_store_home（否则 422「页面类型不能为空」）。
 * is_open：缺省/null → true；false/0/「false」「0」→ false，其余 true。**my+开启同模板已有启用 → 200 成功信封内 {status:false,message:已经有启用的模版,status_code:422}**。
 * page_share_title/desc/imageUrl 非 null 才存；regionauth_id 非 null 须整数（否则 422「regionauth_id 格式不正确」）。
 */
@Schema(name = "WechatCustomizePageCreateBody")
public class WechatCustomizePageCreateBodyDoc {

	@Schema(description = "模板名称（trim 必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "yykweishop")
	public String template_name;

	@Schema(description = "页面名称（trim 必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "活动页")
	public String page_name;

	@Schema(description = "页面描述（trim 必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "双十一活动页")
	public String page_description;

	@Schema(description = "页面类型（null/0/空 → normal；枚举 normal/salesperson/category/my/task_share/enterprise_store_home）", example = "normal")
	public Object page_type;

	@Schema(description = "是否启用（缺省 true；false/0/「false」「0」→ false）", example = "1")
	public Object is_open;

	@Schema(description = "分享标题（非 null 才存）", example = "分享标题")
	public String page_share_title;

	@Schema(description = "分享描述（非 null 才存）", example = "分享描述")
	public String page_share_desc;

	@Schema(description = "分享图片 URL（非 null 才存）", example = "https://example.com/share.png")
	public String page_share_imageUrl;

	@Schema(description = "区域ID（非 null 须整数）", example = "0")
	public Object regionauth_id;
}
