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
 * 仅 OpenAPI 文档；头尾部保存请求体（@FlexibleBody 类型化 DTO PcTemplateHeaderFooterSaveRequest，2 键，未知键忽略）。
 * JSON 与表单/query 双通道（FlexibleBodyMethodArgumentResolver）；body 整体缺失 → 422「请求体不能为空」；JSON body 非法 JSON/字段类型不匹配 → 真实 400「请求体格式错误」。
 * page_name：trim 必填（缺失/空白 → 422「未查询到更新数据」ResourceException）；>20 字符 → 422「page_name 长度不能超过 20」。
 * config：JsonNode 任意 JSON（null/缺失 → params 存 null；字符串原样存；对象/数组序列化存；序列化失败 → 422「config 不是合法 JSON」）。
 */
@Schema(name = "ThemePcTemplateHeaderFooterSaveBody")
public class ThemePcTemplateHeaderFooterSaveBodyDoc {

	@Schema(description = "头尾名称（trim 必填 ≤20 字符；如 header/footer；缺失/空白 → 422「未查询到更新数据」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "header")
	public String page_name;

	@Schema(description = "装修配置（任意 JSON：null/缺失 → params=null；字符串原样；对象/数组序列化）", example = "{\"type\":\"W0001\",\"data\":{}}")
	public Object config;
}
