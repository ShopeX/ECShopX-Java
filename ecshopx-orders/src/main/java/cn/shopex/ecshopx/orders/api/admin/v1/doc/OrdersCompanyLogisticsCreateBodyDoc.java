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
 * 仅 OpenAPI 文档；创建公司物流请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CompanyRelLogisticsController.createCompanyLogistics}（:94-110）merged=query+body（body 覆盖）+
 * {@code CompanyRelLogisticsAdminCreateService.createCompanyLogistics}（:41-82）+
 * {@code CompanyRelLogisticsAdminCreateParamValidator.validateAndNormalize}（:41-78）。读取 5 键：
 * corp_id（必填；null/空白/非 int → 422「物流公司id必填」）、corp_name（必填；空白 → 422「物流公司简称必填」）、
 * corp_code（必填；空白 → 422「快递鸟代码必填」）、kuaidi_code（必填；空白 → 422「快递100代码必填」）、
 * distributor_id（可选；缺省 0；parseDistributorId：小数/科学计数/负数/非数字 → 422「distributor_id 格式错误」，允许前导 +）。
 * company_id 超出 int 范围 → 422「company_id 无效」。company_id/operator_id 由 JWT 注入；supplier 会话 supplier_id=operator_id 否则 0。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "OrdersCompanyLogisticsCreateBody",
		description = "创建公司物流请求体（corp_id/corp_name/corp_code/kuaidi_code 必填；distributor_id 可选）")
public class OrdersCompanyLogisticsCreateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "物流公司 ID（必填；int，null/空白/非整数 → 422「物流公司id必填」）",
			example = "1")
	public Integer corp_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "物流公司简称（必填；空白 → 422「物流公司简称必填」）",
			example = "顺丰")
	public String corp_name;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "快递鸟代码（必填；空白 → 422「快递鸟代码必填」）",
			example = "SF")
	public String corp_code;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "快递100代码（必填；空白 → 422「快递100代码必填」）",
			example = "shunfeng")
	public String kuaidi_code;

	@Schema(
			description = "分销商/门店 ID（可选；缺省 0；小数/科学计数/负数/非数字 → 422「distributor_id 格式错误」，允许前导 +）",
			example = "0")
	public Long distributor_id;
}