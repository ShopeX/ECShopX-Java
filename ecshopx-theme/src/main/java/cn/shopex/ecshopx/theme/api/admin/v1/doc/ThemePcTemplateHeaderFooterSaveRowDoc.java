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
 * 仅 OpenAPI 文档；头尾部保存成功行（ThemePcTemplateContentRowMapper.toRowMap 恒 8 键，**无语言覆盖**——保存后 selectById 原始行；
 * 非默认语种保存时 params 恒 null，译文在语言分表）。sort_by 恒 null（插入时置 null）。
 */
@Schema(name = "ThemePcTemplateHeaderFooterSaveRow")
public class ThemePcTemplateHeaderFooterSaveRowDoc {

	@Schema(description = "内容行ID", example = "3001")
	public Long theme_pc_template_content_id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "模板ID（头尾行恒 0）", example = "0")
	public Long theme_pc_template_id;

	@Schema(description = "名称（page_name trim 后）", example = "header")
	public String name;

	@Schema(description = "装修配置 JSON 文本（默认语种存 config；非默认语种恒 null；config null → null）", example = "{\"type\":\"W0001\",\"data\":{}}")
	public String params;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764979200")
	public Integer updated;

	@Schema(description = "排序（头尾插入恒 null）")
	public Integer sort_by;
}
