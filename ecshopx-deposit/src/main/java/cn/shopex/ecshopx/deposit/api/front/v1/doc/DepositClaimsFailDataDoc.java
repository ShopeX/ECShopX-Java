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
 * 仅 OpenAPI 文档；JWT claims 身份缺陷业务失败 data（HTTP 200 嵌入 422，ResourceException → DINGO）。文案二种：商户ID必填（company_id 缺失/空白/非 Long；正整数校验已在 verify 拦下走 401）/ 用户ID必填（user_id 缺失/空白/非 Long）。无 code 键。
 */
@Schema(name = "DepositClaimsFailData")
public class DepositClaimsFailDataDoc {

	@Schema(description = "错误文案（商户ID必填 / 用户ID必填）", example = "用户ID必填")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
