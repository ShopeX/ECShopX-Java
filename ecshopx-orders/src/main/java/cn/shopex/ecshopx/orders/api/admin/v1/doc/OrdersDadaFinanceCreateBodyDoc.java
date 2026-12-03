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
 * 仅 OpenAPI 文档；达达充值链接请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DadaFinanceController.recharge}（:69-107）merged=query+body（body 覆盖）仅读 1 键 amount：
 * null / String trim 空白 / 非字符串 String.valueOf().trim() 空白 → BadRequestException「充值金额必填」
 * （OrdersAdminV1ExceptionAdvice → HTTP 200 嵌入 422）；**无本地数值校验**，trim 后原样透传达达 /api/recharge
 * （DadaLocalDeliveryRechargeHttpService:59-63 inner.amount），格式错误由达达侧返回动态 msg。
 * notify_url 由请求 URL 推导（financial/distribution/dada，剥离 legacy index.php/ 中缀），非入参。
 * company_id 由 Operator JWT 注入。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "OrdersDadaFinanceCreateBody",
		description = "达达充值链接请求体（amount 必填）")
public class OrdersDadaFinanceCreateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "充值金额（**必填**；字符串化 trim 非空即可，无本地数值校验，原样透传达达 API；"
					+ "null/空白 → 422「充值金额必填」；格式错误由达达侧返回动态 msg）",
			example = "100")
	public Object amount;
}