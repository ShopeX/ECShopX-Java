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
 * 仅 OpenAPI 文档；获取佣金提现支付信息参数失败信封（HTTP 仍 200）：
 * cash_withdrawal_id 空白 → BadRequestException「参数错误」，方法级 DINGO_400 →
 * GlobalExceptionHandler → {@code {"data":{message,status_code:400}}}（**嵌入 400**）。
 */
@Schema(
		name = "PopularizeCashWithdrawalPayInfoBizFailEnvelope",
		description = "参数失败（HTTP 200，data.status_code=400）")
public class PopularizeCashWithdrawalPayInfoBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeCashWithdrawalPayInfoBizFailDataDoc data;

	@Schema(name = "PopularizeCashWithdrawalPayInfoBizFailData")
	public static class PopularizeCashWithdrawalPayInfoBizFailDataDoc {

		@Schema(description = "错误文案，固定「参数错误」（path 空白）", example = "参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}