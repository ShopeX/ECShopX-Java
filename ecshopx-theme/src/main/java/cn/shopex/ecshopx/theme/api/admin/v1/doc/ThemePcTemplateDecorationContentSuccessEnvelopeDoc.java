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
 * 仅 OpenAPI 文档；获取 PC 模板装修内容成功信封（标准 ApiResult）。
 * **GET 有写副作用（@Transactional，seedIfMissing=true）**：header/footer 无行或 params 空 → INSERT 默认头/尾配置；
 * 页面分支无内容行 → INSERT 默认页面 DSL 并回写 params.id；多内容行优先含 DSL 标记行。
 * 模板定位：theme_pc_template_id 优先（非法 → 空内容）；custom+page_id 次之；否则 page_type（缺省 index，home→index）+
 * status=1+distributor_id 匹配（LIMIT 1 按 ID 升序）。语言分表覆盖后输出。@Activated(routeAlias="pctemplate.getDecorationContent")。
 */
@Schema(name = "ThemePcTemplateDecorationContentSuccessEnvelope")
public class ThemePcTemplateDecorationContentSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "装修内容（恒 3 键）")
	public ThemePcTemplateDecorationContentDataDoc data;
}
