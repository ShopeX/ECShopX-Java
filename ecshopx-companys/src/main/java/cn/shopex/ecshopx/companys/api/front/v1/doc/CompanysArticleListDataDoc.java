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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；文章列表 data（恒 3 键 total_count/list/province_list）。province_list=本租户文章 regions_id 首元素聚合（动态省对象数组；无 → []）。
 */
@Schema(name = "CompanysArticleListData")
public class CompanysArticleListDataDoc {

	@Schema(description = "过滤后总数", example = "1")
	public Integer total_count;

	@Schema(description = "文章行数组（见 CompanysArticleListRow）")
	public java.util.List<CompanysArticleListRowDoc> list;

	@Schema(description = "省聚合（regions_id JSON 首元素；动态省对象；无 → []）", example = "[]")
	public java.util.List<Object> province_list;
}
