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
 * 仅 OpenAPI 文档；头尾部保存成功信封（标准 ApiResult）。副作用（@Transactional）：theme_pc_template_content UPSERT
 * （company_id+name 精确匹配 ID 升序 LIMIT 1；无则 INSERT theme_pc_template_id=0）+ 语言分表写入：
 * 默认语种写主表 params 并同步语言分表（非空字段才同步）；非默认语种主表 params 置 null，只写分表 name/params。
 * @Activated(routeAlias="pctemplate.saveHeaderOrFooter")；POST 触发类级 @ShopLog。
 */
@Schema(name = "ThemePcTemplateHeaderFooterSaveSuccessEnvelope")
public class ThemePcTemplateHeaderFooterSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后原始行（恒 8 键，无语言覆盖）")
	public ThemePcTemplateHeaderFooterSaveRowDoc data;
}
