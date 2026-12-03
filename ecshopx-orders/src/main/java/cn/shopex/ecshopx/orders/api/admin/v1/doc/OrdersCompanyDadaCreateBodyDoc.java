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
 * 仅 OpenAPI 文档；创建达达同城配请求体（{@code CompanyRelDadaController.createCompanyRelDada} + CompanyRelDadaCreateParamValidator.validateAndNormalize:34-135）。
 * @FlexibleBody(required=false) Map 双通道：query/form 全量合并 + body 覆盖（**body 优先**）；数组值取首元素（firstMerged:153-167）。
 * 布尔等价解析（parseBooleanEquivalence:176-207）：接受 JSON 布尔、数字 0/1、字符串 "0"/"1"；
 * **字符串 "true"/"false" 被拒绝**（返回 null → 类型错误）；其它值 → 类型错误。
 * 全部校验失败抛 BadRequestException → 类级 badRequest=DINGO_422 → HTTP 200 嵌入 422。
 * status=true（已开通过）时 source_id 必填；status=false 时可选，且更新路径 null 会**覆盖清空**既有 source_id（service:103）。
 */
@Schema(name = "OrdersCompanyDadaCreateBody")
public class OrdersCompanyDadaCreateBodyDoc {

	@Schema(description = "开通状态（**必填**；布尔等价：JSON 布尔/0/1/\"0\"/\"1\"，字符串 \"true\"/\"false\" 拒绝；true 已开通过〔须自带 source_id〕/false 未开通过〔可触发自动注册〕；缺失/空白 → 422「开通状态必填」；不可解析 → 422「开通状态参数类型错误」）", example = "0")
	public Object status;

	@Schema(description = "商户手机号（**必填**；trim 后 ^1[3-9]\\d{9}$；缺失 → 422「商户手机号必填」；格式错 → 422「请输入正确的手机号」）", example = "13800000000")
	public Object mobile;

	@Schema(description = "商户城市名称（**必填**；≤255 字符；缺失 → 422「商户城市名称不能为空」；超长 → 422「商户城市名称不能超过255个字符」）", example = "上海市")
	public Object city_name;

	@Schema(description = "企业全称（**必填**；≤50 字符；缺失 → 422「企业全称不能为空」；超长 → 422「企业全称不能超过50个字符」）", example = "示例企业有限公司")
	public Object enterprise_name;

	@Schema(description = "企业地址（**必填**；≤100 字符；缺失 → 422「企业地址不能为空」；超长 → 422「企业地址不能超过100个字符」）", example = "示例路 1 号")
	public Object enterprise_address;

	@Schema(description = "联系人姓名（**必填**；≤50 字符；缺失 → 422「联系人姓名不能为空」；超长 → 422「联系人姓名不能超过50个字符」）", example = "张三")
	public Object contact_name;

	@Schema(description = "联系人电话（**必填**；trim 后 ^1[3-9]\\d{9}$；缺失 → 422「联系人电话不能为空」；格式错 → 422「请输入正确的联系人电话」）", example = "13900000000")
	public Object contact_phone;

	@Schema(description = "邮箱地址（**必填**；trim 后 ^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$；缺失 → 422「邮箱地址必填」；格式错 → 422「邮箱地址格式错误」）", example = "shop@example.com")
	public Object email;

	@Schema(description = "运费承担方（**必填**；布尔等价：0/false 商家承担，1/true 买家承担；缺失/空白 → 422「运费承担方不能为空」；不可解析 → 422「运费承担方类型错误」）", example = "0")
	public Object freight_type;

	@Schema(description = "是否开启同城配（**必填**；布尔等价；缺失/空白 → 422「是否开启同城配不能为空」；不可解析 → 422「是否开启参数类型错误」；status=false 且 is_open=true 时可能触发达达商户自动注册）", example = "1")
	public Object is_open;

	@Schema(description = "达达商户 ID（条件键；status=true 时**必填**，缺失 → 422「达达商户ID必填」，trim 后 ≤50 否则 422「达达商户ID最大长度50」；status=false 时可选，空白归一 null，更新路径会覆盖既有值）", example = "1239307635")
	public Object source_id;
}