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
 * 仅 OpenAPI 文档；编辑 PC 模板成功信封（标准 ApiResult）。data=更新后重查行恒 11 键（复用 Row schema；deleted_at 恒 null）。
 * 副作用（@Transactional）：条件 UPDATE theme_pc_template（有主表字段变更才写并置 updated=now）+
 * 非默认语种标题/描述语言分表 UPSERT；影响非 1/回读失败 → 422「未查询到更新数据」。PUT 触发 @ShopLog。
 * @Activated(routeAlias="pctemplate.edit")。
 */
@Schema(name = "ThemePcTemplateEditSuccessEnvelope")
public class ThemePcTemplateEditSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后行（恒 11 键）")
	public ThemePcTemplateRowDoc data;
}
