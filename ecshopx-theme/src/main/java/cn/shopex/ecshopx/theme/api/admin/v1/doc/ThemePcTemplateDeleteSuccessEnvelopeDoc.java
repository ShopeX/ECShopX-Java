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
 * 仅 OpenAPI 文档；删除 PC 模板成功信封（标准 ApiResult）。
 * 副作用（@Transactional）：**物理删除**——删主表全部语言译文 → DELETE theme_pc_template（影响非 1 → 422）→
 * 删关联内容各语言译文 → DELETE theme_pc_template_content（同模板全部行）。DELETE 触发 @ShopLog。
 * @Activated(routeAlias="pctemplate.delete")。
 */
@Schema(name = "ThemePcTemplateDeleteSuccessEnvelope")
public class ThemePcTemplateDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ThemePcTemplateDeleteSuccessDataDoc data;
}
