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
 * 仅 OpenAPI 文档；数云线下权益回调**成功**信封（HTTP 200，键顺序 code/message/data）。
 *
 * <p>**code 为整数**（与等级回调的字符串 code 不同）。批量发放成功恒 10000；
 * message 取决于批次状态：pending/processing → 「异步批量发放处理中，请稍后重试或依赖数云明细推送获取结果」，
 * 其它 → 「发送成功」。
 *
 * <p>data 仅 1 键 **batchId**，其值是**入参 requestId 的回显**（不是数据库自增主键）。
 */
@Schema(
		name = "ShuyunOfflineBenefitBatchSendSuccessEnvelope",
		description = "数云线下权益批量发放成功信封（HTTP 200；code 整数、data.batchId 回显 requestId）")
public class ShuyunOfflineBenefitBatchSendSuccessEnvelopeDoc {

	@Schema(description = "结果码（整数，成功固定 10000）", example = "10000")
	public Integer code;

	@Schema(
			description = "说明文案（批次仍在处理 → 异步处理中提示；已完成 → 发送成功）",
			example = "异步批量发放处理中，请稍后重试或依赖数云明细推送获取结果",
			allowableValues = {"异步批量发放处理中，请稍后重试或依赖数云明细推送获取结果", "发送成功"})
	public String message;

	@Schema(description = "批次信息（恒 1 键）")
	public ShuyunOfflineBenefitBatchSendDataDoc data;

	@Schema(name = "ShuyunOfflineBenefitBatchSendData", description = "批量发放批次信息（batchId）")
	public static class ShuyunOfflineBenefitBatchSendDataDoc {

		@Schema(description = "批次 ID（**回显入参 requestId**）", example = "req-20261208-0001")
		public String batchId;
	}
}