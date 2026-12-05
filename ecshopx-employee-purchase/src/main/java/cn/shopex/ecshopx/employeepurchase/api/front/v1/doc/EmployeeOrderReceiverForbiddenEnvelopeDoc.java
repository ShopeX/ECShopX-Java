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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；非本人订单 ForbiddenException（只能修改自己的订单）→ 类级 DingoResponse 存在 → GlobalExceptionHandler.handleForbidden dingoStyleError → HTTP 200 {data:{message,status_code:403}}（无 code 键；区别拦截器 disabled 真实 403 403001）。
 */
@Schema(name = "EmployeeOrderReceiverForbiddenEnvelope")
public class EmployeeOrderReceiverForbiddenEnvelopeDoc {

	@Schema(description = "嵌入 403 data（无 code 键）")
	public EmployeeOrderReceiverForbiddenData data;

	@Schema(name = "EmployeeOrderReceiverForbiddenData", description = "ForbiddenException + DingoResponse → HTTP 200 嵌入 403")
	public static class EmployeeOrderReceiverForbiddenData {

		@Schema(description = "固定文案", example = "只能修改自己的订单")
		public String message;

		@Schema(description = "嵌入状态码，固定 403", example = "403")
		public Integer status_code;
	}
}
