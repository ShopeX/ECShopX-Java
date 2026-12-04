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
 * 仅 OpenAPI 文档；编辑模板请求体（**@FlexibleBody(required=false) JsonNode，双分支**）。
 * **元信息分支**：body 含 template_title/template_pic/regionauth_id 任一键（值非布尔 false）→ 仅 UPDATE 三字段
 * （**未提供的键置空串/0——非保留原值**；regionauth_id 整数/整值浮点/数字字符串，非法 → 422「regionauth_id 无效」）。
 * **装修分支**（无元信息键）：读取 pages_template_id（宽松解析，非法 → null 匹配 pages_template_id IS NULL 行）、
 * template_name（须文本非空否则 422「缺少模板展示类型」；缺省 yykweishop）、template_content（对象/数组/JSON 文本；非法文本 → null）、
 * element_edit_status（须整数否则 422「element_edit_status 格式错误」；null 落 null）。
 * template_content 非空对象须含 content 数组（结构错误各 422 文案）；content 元素=挂件配置（id>0 更新既有（不匹配 → 422「挂件 id 与模板不匹配」），
 * 否则新建并回写 params.id）；**未出现的旧挂件删除**；递归收集 meber_tags 校验（422「标签不存在或不可用」）。
 * body 非对象 → 422「请求体格式错误」。company_id 取 Operator JWT。
 */
@Schema(name = "ThemePagesTemplateEditBody")
public class ThemePagesTemplateEditBodyDoc {

	@Schema(description = "模板ID（装修分支；宽松解析（整数/整值浮点/数字字符串），非法 → null → 匹配 pages_template_id IS NULL 的装修行）",
			example = "101")
	public Long pages_template_id;

	@Schema(description = "模板名称（**键存在触发元信息分支**；asText，null → 空串落库）", example = "默认首页模板（改）")
	public String template_title;

	@Schema(description = "模板预览图（元信息分支；null → 空串落库）", example = "https://cdn.example.com/tpl/2.png")
	public String template_pic;

	@Schema(description = "区域授权ID（元信息分支；整数/整值浮点/数字字符串；非法 → 422「regionauth_id 无效」；null → 0）", example = "0")
	public Object regionauth_id;

	@Schema(description = "模板展示类型标识（装修分支；须文本非空否则 422「缺少模板展示类型」；缺省 yykweishop）", example = "default")
	public String template_name;

	@Schema(description = "装修内容（装修分支；对象/数组/JSON 文本；非空对象须含 content 数组（挂件配置元素：id/name/params 各键/meber_tags 等，动态透传）；null/非法文本 → 落库文本 null）",
			example = "{\"content\":[{\"id\":5001,\"name\":\"goodsScroll\",\"base\":{\"title\":\"推荐商品\"},\"meber_tags\":[3]}]}")
	public Object template_content;

	@Schema(description = "元素编辑状态（装修分支；须 JSON 整数否则 422「element_edit_status 格式错误」；缺失/null 落 null）", example = "1")
	public Integer element_edit_status;
}
