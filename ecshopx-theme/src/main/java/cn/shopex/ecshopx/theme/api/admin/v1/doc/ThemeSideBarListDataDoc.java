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
 * 仅 OpenAPI 文档；侧边栏列表 data（恒 2 键）。WHERE company_id（可选 regionauth_id/id 精确、name LIKE、pages LIKE %,page_type,%）
 * ORDER BY id DESC；total=0 → list=[]；分页 Page(page,pageSize,false) 不重复计数。
 */
@Schema(name = "ThemeSideBarListData")
public class ThemeSideBarListDataDoc {

	@Schema(description = "总数（selectCount）", example = "1")
	public Long total_count;

	@Schema(description = "当前页行（恒 8 键）")
	public java.util.List<ThemeSideBarListRowDoc> list;
}
