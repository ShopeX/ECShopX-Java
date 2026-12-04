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
 * 仅 OpenAPI 文档；模板详情 template_content（**对象形态**，恒 2 键 list/config）。
 * list=全部装修组件行；config=**params 同时含 name 与 base 键的组件 params 深拷贝**（经 templateFilter 二次处理）数组。
 */
@Schema(name = "ThemePagesTemplateDetailContent")
public class ThemePagesTemplateDetailContentDoc {

	@Schema(description = "装修组件行数组（每行恒 6 键）")
	public java.util.List<ThemePagesTemplateDetailComponentDoc> list;

	@Schema(description = "配置数组（含 name+base 的 params 深拷贝；元素键集动态，样例同上 params）",
			example = "[{\"name\":\"goodsScroll\",\"base\":{\"title\":\"推荐商品\"}}]")
	public java.util.List<Object> config;
}
