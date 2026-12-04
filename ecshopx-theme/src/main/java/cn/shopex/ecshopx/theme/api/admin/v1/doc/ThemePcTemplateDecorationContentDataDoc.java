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
 * 仅 OpenAPI 文档；PC 模板装修内容 data（formatDecorationContent，**恒 3 键 id/name/config**）。
 * id=内容行ID **字符串**（无内容 → 0 整数）；name=header/footer 或空串；config=装修 DSL JSON 文本
 * （含 ECX_SP_WEB_DECORATION_DSL_V1 标记；存储 URL 已归一化；**键集由 DSL 决定**：id/route/components 等，样例为默认种子形态）。
 * 无匹配模板/ID 非法 → {id:0,name:"",config:""}。
 */
@Schema(name = "ThemePcTemplateDecorationContentData")
public class ThemePcTemplateDecorationContentDataDoc {

	@Schema(description = "内容行ID（字符串；无内容 → 0 整数）", example = "3001")
	public Object id;

	@Schema(description = "名称（header/footer 分支为对应值；页面分支空串）", example = "")
	public String name;

	@Schema(description = "装修 DSL JSON 文本（存储 URL 归一化；DSL 键集动态：标记/id/路由/组件树等）",
			example = "{\"marker\":\"ECX_SP_WEB_DECORATION_DSL_V1\",\"id\":3001,\"components\":[]}")
	public String config;
}
