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
 * 仅 OpenAPI 文档；设置青龙编码请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CompanyRelLogisticsController.setQinglongcode}（:506-518）merged=query+body（body 覆盖）+
 * {@code KdniaoQinglongSettingAdminService.setQinglongcode}（:40-63）仅读 1 键 qinglong_code：
 * 缺失/null/空数组/空对象/空白字符串 → BadRequestException「青龙物流编码必填」
 * （{@code OrdersAdminV1ExceptionAdvice} → HTTP 200 {data:{message,status_code:422}}）；
 * 其余非 null 值经 String.valueOf(raw).trim() 字符串化后写入 Redis（无长度上限）。
 * company_id 由 JWT 注入。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "OrdersCompanyLogisticsQinglongcodeSetBody",
		description = "设置青龙编码请求体（qinglong_code 必填）")
public class OrdersCompanyLogisticsQinglongcodeSetBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description =
					"青龙物流编码（必填；缺失/null/空数组/空对象/空白 → 422「青龙物流编码必填」；"
							+ "非字符串值按 String.valueOf().trim() 字符串化后存储）",
			example = "QL001")
	public String qinglong_code;
}