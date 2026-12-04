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
 * 仅 OpenAPI 文档；模板展示设置信息成功信封（标准 ApiResult）。data 双形态：行（11 键+条件键 tab_bar_lang）或 **[]**
 * （按（company_id,regionauth_id,pages_template_id）无记录——仍成功）。只读，无写副作用。
 * @Activated(routeAlias="pagestemplateset.getInfo")；类级 @ShopLog。
 */
@Schema(name = "ThemePagesTemplateSetInfoSuccessEnvelope")
public class ThemePagesTemplateSetInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置行或 []（无记录）",
			oneOf = {ThemePagesTemplateSetInfoRowDoc.class, java.util.List.class})
	public Object data;
}
