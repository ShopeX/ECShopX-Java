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

package cn.shopex.ecshopx.payment.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付配置保存越权失败信封（HTTP 仍 200）：
 * PaymentSettingSaveService:104-107 mayRead 失败 → ForbiddenException「无权限」，
 * GlobalExceptionHandler.handleForbidden 检测到类级 @DingoResponse → dingoStyleError(msg,403)
 * → {@code {"data":{message:"无权限",status_code:403}}}（**HTTP 200 嵌入 403，非真实 403**）。
 */
@Schema(
		name = "PaymentSettingSaveForbiddenEnvelope",
		description = "越权软失败（HTTP 200，data.status_code=403，无权限）")
public class PaymentSettingSaveForbiddenEnvelopeDoc {

	@Schema(description = "错误详情")
	public PaymentSettingSaveForbiddenDataDoc data;

	@Schema(name = "PaymentSettingSaveForbiddenData")
	public static class PaymentSettingSaveForbiddenDataDoc {

		@Schema(description = "错误文案，固定「无权限」（distributor 会话 JWT distributor_id≤0/不符、或店铺非本公司）",
				example = "无权限")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}