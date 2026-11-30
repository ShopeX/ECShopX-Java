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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；配置门店通用配置请求体（Spring {@code @RequestBody(required=false) String} 原始 JSON）。
 * 证据：{@code ShopsController.setWxShopsSetting} →
 * {@code CompanysAdminRequestMerge.parseWxShopsSettingJsonBodyToBodyMap}（:62-77）：
 * null/空白 → 空 Map；JSON 解析失败 → 422「请求体格式错误」；非对象根（数组/标量）→ 空 Map（仅 query 生效）。
 * query 首个非空白值并入、body 覆盖 → {@code buildWxShopsSettingNormalizedMerged}（:85-93）：
 * 仅 country_code/logo/intro/brand_name/background 五键；logo/intro/brand_name 缺失归 null，
 * background 缺失归空串；其余键忽略。
 * 写侧 {@code WxShopsSettingSetService}（:39-64）：country_code toString trim 空白 → zh-CN；
 * 整键覆盖写 Redis wxShopsSetting:sha1(companyId) 的 {lang:{logo,intro,brand_name,background}}
 * （**其他语言切片丢失**）；序列化失败 → 422「配置序列化失败」。
 */
@Schema(
		name = "CompanysWxShopsSettingSetBody",
		description = "配置门店通用配置请求体（JSON 对象；仅 5 键生效，其余键忽略；query 与 body 同名键 body 优先；"
				+ "**整键覆盖当前语言切片，未传 logo/intro/brand_name 重置为 null、background 重置为空串**）")
public class CompanysWxShopsSettingSetBodyDoc {

	@Schema(
			description = "语言标签（可选；toString trim，空白回落 zh-CN；作存储外层语言键，"
					+ "整键覆盖写——其他语言切片丢失）",
			example = "zh-CN")
	public Object country_code;

	@Schema(description = "统一 logo（可选；值透传存储，通常字符串 URL；**缺失重置为 null**；"
			+ "非 null 时 String.valueOf 同步自营店 logo）", example = "https://example.com/logo.png")
	public Object logo;

	@Schema(description = "门店简介（可选；值透传存储，通常字符串；**缺失重置为 null**）", example = "欢迎光临示例门店")
	public Object intro;

	@Schema(description = "品牌名称（可选；值透传存储，通常字符串；**缺失重置为 null**；"
			+ "非 null 时 String.valueOf 同步自营店名称）", example = "示例品牌")
	public Object brand_name;

	@Schema(description = "背景图（可选；值透传存储，通常字符串；**缺失重置为空串**）", example = "")
	public Object background;
}