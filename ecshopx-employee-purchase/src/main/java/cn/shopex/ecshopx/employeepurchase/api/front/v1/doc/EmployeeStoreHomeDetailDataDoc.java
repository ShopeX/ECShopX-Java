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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；内购店铺主页详情 data（StoreHomePageFrontDetailService.getDetailForFront，15 固定键）。
 * 模板解析：template_name 候选（原名 + yykweishop 兜底）× 搜索计划（行店铺 distributor_index → 行店铺 index → 平台 index）；status=1 优先。
 * 装修分支：自定义页 id>0 → wechat 自定义装修；否则命中模板 id>0 → theme 模板装修；皆无 → 空 detail。
 */
@Schema(name = "EmployeeStoreHomeDetailData", description = "店铺主页详情 data（15 固定键）")
public class EmployeeStoreHomeDetailDataDoc {

	@Schema(description = "店铺主页 id（path id 原样 Long）", example = "1")
	public Long store_home_page_id;

	@Schema(description = "公司 id（DB 行原样）", example = "11")
	public Long company_id;

	@Schema(description = "店铺 id（DB null → 0）", example = "0")
	public Integer distributor_id;

	@Schema(description = "页面名（null → 空串）", example = "内购首页")
	public String page_name;

	@Schema(description = "页面描述（null → 空串）", example = "")
	public String page_description;

	@Schema(description = "分享标题（null → 空串）", example = "")
	public String page_share_title;

	@Schema(description = "分享描述（null → 空串）", example = "")
	public String page_share_desc;

	@Schema(description = "分享图 URL（null → 空串；键名 imageUrl 混合大小写）", example = "")
	public String page_share_imageUrl;

	@Schema(description = "模板标识（null → 空串）", example = "yykweishop")
	public String template_name;

	@Schema(description = "启用状态（DB null → 0；1 启用）", example = "1")
	public Integer is_open;

	@Schema(description = "自定义页 id（DB 原样，可 null）", nullable = true)
	public Long weapp_customize_page_id;

	@Schema(description = "解析命中的模板 id（未命中 → null）", example = "101", nullable = true)
	public Long resolved_pages_template_id;

	@Schema(description = "命中模板摘要（4 键；未命中 → null）", nullable = true)
	public EmployeeStoreHomeTemplateMetaDoc template_meta;

	@Schema(description = "命中模板完整行（20 键；未命中 → null）", nullable = true)
	public EmployeeStoreHomeTemplateRecordDoc pages_template_record;

	@Schema(description = "装修详情（恒在；无内容 → {list:[],config:[]}）")
	public EmployeeStoreHomeTemplateDetailDoc page_template_detail;
}
