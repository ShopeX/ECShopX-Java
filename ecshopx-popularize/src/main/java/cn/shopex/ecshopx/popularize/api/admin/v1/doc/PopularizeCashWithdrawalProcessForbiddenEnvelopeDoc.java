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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；处理佣金提现前置门禁失败信封（HTTP 仍 200）：
 * PopularizeCashWithdrawalProcessRequestGate.validateBeforeProcess:38-56 —— company_id 缺失/空白/非数字 →
 * ForbiddenException「未激活」；assertShopOperatorCompanyActive 失败 → Forbidden「未激活或者被禁止登入」。
 * GlobalExceptionHandler.handleForbidden 检测到方法级 @DingoResponse → dingoStyleError(msg,403)
 * → {@code {"data":{message,status_code:403}}}（**HTTP 200 嵌入 403，非真实 403**）。
 */
@Schema(
		name = "PopularizeCashWithdrawalProcessForbiddenEnvelope",
		description = "门禁失败（HTTP 200，data.status_code=403）")
public class PopularizeCashWithdrawalProcessForbiddenEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeCashWithdrawalProcessForbiddenDataDoc data;

	@Schema(name = "PopularizeCashWithdrawalProcessForbiddenData")
	public static class PopularizeCashWithdrawalProcessForbiddenDataDoc {

		@Schema(description = "错误文案：未激活（company_id 缺失/非法）/ 未激活或者被禁止登入（公司激活校验失败）",
				example = "未激活")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}