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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商户 BadRequestException 失败信封（**真实 HTTP 400 标准 ApiResult**）：
 * 类级 @DingoResponse **badRequest=NONE（缺省）** → {@code GlobalExceptionHandler.handleBadRequest}
 * 返回 {@code ApiResult.fail(400, msg)}（NON_NULL，data 省略）。
 * 如「无效的商户ID」（path id trim 后 parseLong 失败或 ≤0，MerchantController.updateMerchant:394-403）。
 */
@Schema(name = "MerchantBadRequestPlainEnvelope")
public class MerchantBadRequestPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案（如「无效的商户ID」）", example = "无效的商户ID")
	public String msg;
}