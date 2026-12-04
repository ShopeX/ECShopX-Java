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
 * 仅 OpenAPI 文档；模板列表 data（恒 2 键）。WHERE company_id+distributor_id+weapp_pages+未删除（regionauth_id 键存在时等值）
 * ORDER BY created_at DESC 分页。
 */
@Schema(name = "ThemePagesTemplateListData")
public class ThemePagesTemplateListDataDoc {

	@Schema(description = "总数（selectCount）", example = "1")
	public Long total_count;

	@Schema(description = "当前页行（每行恒 20 键）")
	public java.util.List<ThemePagesTemplateListRowDoc> list;
}
