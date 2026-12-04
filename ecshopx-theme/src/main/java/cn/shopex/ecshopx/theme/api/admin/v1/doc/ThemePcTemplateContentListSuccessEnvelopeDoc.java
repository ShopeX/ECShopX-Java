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
 * 仅 OpenAPI 文档；PC 模板内容成功信封（标准 ApiResult，**data 为数组**：每元素恒 3 键）。
 * theme_pc_template_id 缺失/空白/≤0/模板不存在/已删除/无内容行 → data=[]；非整数 → 422「theme_pc_template_id 无效」。
 * 只读（价格解析查询），无写副作用。@Activated(routeAlias="pctemplate.getTemplateContent")；类级 @ShopLog。
 */
@Schema(name = "ThemePcTemplateContentListSuccessEnvelope")
public class ThemePcTemplateContentListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "内容元素数组（每元素恒 3 键；无内容 []）")
	public java.util.List<ThemePcTemplateContentItemDoc> data;
}
