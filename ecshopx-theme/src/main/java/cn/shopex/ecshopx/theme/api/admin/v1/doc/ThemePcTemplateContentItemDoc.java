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
 * 仅 OpenAPI 文档；PC 模板内容元素（getTemplateContent 每内容行恒 3 键 id/name/config）。
 * config=装修 DSL JSON 文本（语言覆盖后解析；**商品价格解析回填**（W0002/W0005/W0012/W0015/W0018/W0006 组件递归收集 item id）
 * + item 分类回填；非对象/非法 JSON → 422「装修数据不合法」）。
 */
@Schema(name = "ThemePcTemplateContentItem")
public class ThemePcTemplateContentItemDoc {

	@Schema(description = "内容行ID", example = "3001")
	public Long id;

	@Schema(description = "名称（null → 空串）", example = "")
	public String name;

	@Schema(description = "装修 DSL JSON 文本（价格/分类已回填；键集动态：type/data/childWidgets 等）",
			example = "{\"type\":\"W0002\",\"data\":[{\"item_id\":4001,\"price\":5000}]}")
	public String config;
}
