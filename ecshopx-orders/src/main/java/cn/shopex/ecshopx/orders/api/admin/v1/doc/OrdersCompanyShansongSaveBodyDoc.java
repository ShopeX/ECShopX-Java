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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存闪送配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CompanyRelShansongController.saveInfo} merged=query+body（body 覆盖）+
 * {@code CompanyRelShansongAdminSaveService.saveInfo}（:40-113）读取 6 键（全部必填）：
 * shop_id/client_id/app_secret（requireNonBlankString:148-157，String.valueOf().trim()，null/空白 → 422）、
 * online/is_open（isMissingForBooleanField:159-167：仅 null/空白 String 计缺失）、
 * freight_type（isMissingForFreightType:169-175：字符串化后空白计缺失）；
 * 布尔等价解析 parseCoercedBooleanValue:177-203：JSON 布尔 / Number.intValue() 1→true 0→false 其它→类型错误 /
 * 字符串 trim 小写 "1"/"true"/"on"/"yes"→true、"0"/"false"/"off"/"no"→false，其它→类型错误。
 * 全部校验失败抛 BadRequestException → OrdersAdminV1ExceptionAdvice → HTTP 200 嵌入 422。
 * company_id 由 Operator JWT 注入。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "OrdersCompanyShansongSaveBody",
		description = "保存闪送配置请求体（6 键全部必填）")
public class OrdersCompanyShansongSaveBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "闪送商户 ID（**必填**；String.valueOf().trim() 后存储；null/空白 → 422「商户ID必填」）",
			example = "10001")
	public Object shop_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "App-key（**必填**；trim 后存储；null/空白 → 422「App-key必填」）",
			example = "ss-app-key")
	public Object client_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "App-密钥（**必填**；trim 后存储；null/空白 → 422「App-密钥必填」）",
			example = "ss-app-secret")
	public Object app_secret;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "是否上线（**必填**；布尔等价：JSON 布尔 / 数字 intValue 1→true 0→false / "
					+ "字符串 \"1\"/\"true\"/\"on\"/\"yes\"/\"0\"/\"false\"/\"off\"/\"no\" 大小写不敏感 trim；"
					+ "null/空白字符串 → 422「是否上线必填」；其它非空不可解析 → 422「是否上线类型错误」）",
			example = "1")
	public Object online;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "运费承担方（**必填**；布尔等价同 online；false 商家承担 / true 买家承担；"
					+ "null/字符串化后空白 → 422「运费承担方必填」；不可解析 → 422「运费承担方类型错误」）",
			example = "0")
	public Object freight_type;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "是否开启（**必填**；布尔等价同 online；null/空白字符串 → 422「是否开启必填」；"
					+ "其它非空不可解析 → 422「是否开启参数类型错误」）",
			example = "1")
	public Object is_open;
}