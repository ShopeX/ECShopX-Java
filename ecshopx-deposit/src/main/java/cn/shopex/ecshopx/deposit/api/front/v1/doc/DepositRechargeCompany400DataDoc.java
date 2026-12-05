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


package cn.shopex.ecshopx.deposit.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；claims.company_id 缺陷失败 data（HTTP 200 嵌入 400，BadRequestException(缺少企业信息) → DINGO_400，无 code 键）。证据：RechargeController.requireCompanyIdFromClaims（null/空白/非 Long/≤0；正整数缺陷通常已被 verify 拦下走 401）。
 */
@Schema(name = "DepositRechargeCompany400Data")
public class DepositRechargeCompany400DataDoc {

	@Schema(description = "固定文案", example = "缺少企业信息")
	public String message;

	@Schema(description = "嵌入状态码，固定 400", example = "400")
	public Integer status_code;
}
