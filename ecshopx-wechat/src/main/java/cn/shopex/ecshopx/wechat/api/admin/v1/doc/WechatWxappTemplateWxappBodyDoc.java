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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信模板编辑请求体（@FlexibleBody(required=false) Map；13 键白名单逐键 **body containsKey 优先（含 null），否则 query 参数**）。
 * id 必填：null/false/0/空串/"0"/非整数串/集合/Map → 422「参数错误」（非整数串 → 「未查询到更新数据」）；行不存在 → 422「未查询到更新数据」。
 * 文本/数字键（key_name/name/tag/template_id/template_id_2/version/description/created/updated）：**falsy（null/false/0/空串/字符串0/空集合）跳过不更新**；template_id 系/created/updated 整数解析失败 → 422「参数错误」。
 * is_only：非 null 即更新（1/true/yes/on → true；0/false/no/off/空串 → false；其他串 → true）；is_disabled：非 null 即更新（**取反**：falsy 含字符串 false → is_disabled=false）。
 * domain：truthy 才更新；字符串须 JSON 对象/数组（否则 422「参数错误」）；Map/List 序列化；其他类型 → 422。
 * updated 未提供或 falsy → 自动当前秒。common.system-is-saas=true → 422「当前系统无权限」。
 */
@Schema(name = "WechatWxappTemplateWxappBody")
public class WechatWxappTemplateWxappBodyDoc {

	@Schema(description = "模板行 id（必填；0/false/空/非整数 → 422）", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
	public Object id;

	@Schema(description = "模板 key（falsy 跳过）", example = "yykweishop")
	public Object key_name;

	@Schema(description = "模板显示名（falsy 跳过）", example = "默认商城模板")
	public Object name;

	@Schema(description = "模板标签（falsy 跳过）", example = "default")
	public Object tag;

	@Schema(description = "微信模板ID（falsy 跳过；整数解析失败 → 422「参数错误」）", example = "12")
	public Object template_id;

	@Schema(description = "微信模板ID2（falsy 跳过；整数解析失败 → 422）", example = "0")
	public Object template_id_2;

	@Schema(description = "模板版本（falsy 跳过）", example = "v1.0.1")
	public Object version;

	@Schema(description = "模板描述（falsy 跳过）", example = "默认模板")
	public Object description;

	@Schema(description = "是否独占（非 null 即更新；1/true/yes/on → true；0/false/no/off/空串 → false；其他串 → true）", example = "false")
	public Object is_only;

	@Schema(description = "域名 JSON（truthy 才更新；字符串须 JSON 对象/数组；Map/List 序列化；键随五列域名）", example = "{\"requestdomain\":[\"https://api.example.com\"]}")
	public Object domain;

	@Schema(description = "是否禁用（非 null 即更新，值取反：falsy 含字符串 false → is_disabled=false）", example = "false")
	public Object is_disabled;

	@Schema(description = "创建时间秒（falsy 跳过；整数解析失败 → 422）", example = "1767225600")
	public Object created;

	@Schema(description = "更新时间秒（falsy 跳过；缺省自动当前秒）", example = "1767225600")
	public Object updated;
}
