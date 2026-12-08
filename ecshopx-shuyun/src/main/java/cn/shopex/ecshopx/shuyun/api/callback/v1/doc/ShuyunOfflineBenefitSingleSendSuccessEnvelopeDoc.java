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

package cn.shopex.ecshopx.shuyun.api.callback.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；数云线下权益单笔发放**HTTP 200**信封（键顺序 code/message/data）。
 *
 * <p>**code 由 benefitCode 与 message 推导**：
 * <ul>
 *   <li>benefitCode 非空 → **10000**（发券成功）</li>
 *   <li>benefitCode 为空且 message 含「异步发放处理中」→ **10001**（仍在处理）</li>
 *   <li>benefitCode 为空且其它 message → **50001**（发券失败，HTTP 仍 200）</li>
 * </ul>
 *
 * <p>data 恒 2 键：batchId（**回显 requestId**）、benefitCode（未出券时为空串）。
 * message：处理中固定提示；成功「发送成功」；失败取**首条明细的 fail_reason**，无则「发券失败」。
 */
@Schema(
		name = "ShuyunOfflineBenefitSingleSendSuccessEnvelope",
		description = "数云线下权益单笔发放 200 信封（code 10000/10001/50001；data.batchId 回显 requestId）")
public class ShuyunOfflineBenefitSingleSendSuccessEnvelopeDoc {

	@Schema(
			description = "结果码（整数）：10000 成功 / 10001 处理中 / 50001 发券失败（**均 HTTP 200**）",
			example = "10000",
			allowableValues = {"10000", "10001", "50001"})
	public Integer code;

	@Schema(
			description = "说明文案（处理中提示 / 发送成功 / 明细失败原因 / 发券失败）",
			example = "发送成功")
	public String message;

	@Schema(description = "发放结果（恒 2 键）")
	public ShuyunOfflineBenefitSingleSendDataDoc data;

	@Schema(name = "ShuyunOfflineBenefitSingleSendData", description = "单笔发放结果（batchId/benefitCode）")
	public static class ShuyunOfflineBenefitSingleSendDataDoc {

		@Schema(description = "批次 ID（**回显入参 requestId**）", example = "req-20261208-0002")
		public String batchId;

		@Schema(
				description = "券码（**未出券时为空串**：处理中或发券失败）",
				example = "KQ202612080001")
		public String benefitCode;
	}
}