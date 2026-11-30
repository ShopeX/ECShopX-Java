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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；审核提现申请成功信封，对应运行时
 * {@code ApiResult.ok(Map.of("status", true, "data", inner))}（inner 6 键，
 * 取自 {@code WithdrawApplyService.auditWithdraw} 返回行的 id/amount/status/audit_time/auditor/audit_remark）。
 */
@Schema(name = "BsPayWithdrawAuditSuccessEnvelope")
public class BsPayWithdrawAuditSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "审核结果（status + data 两键）")
	public BsPayWithdrawAuditDataDoc data;

	@Schema(name = "BsPayWithdrawAuditData")
	public static class BsPayWithdrawAuditDataDoc {

		@Schema(description = "审核成功恒为 true（失败走异常信封）", example = "true")
		public Boolean status;

		@Schema(description = "审核后的申请摘要（6 键）")
		public BsPayWithdrawAuditRowDoc data;
	}

	@Schema(name = "BsPayWithdrawAuditRow")
	public static class BsPayWithdrawAuditRowDoc {

		@Schema(description = "提现申请 id", example = "1")
		public Long id;

		@Schema(description = "申请金额（分）", example = "10000")
		public Integer amount;

		@Schema(description = "审核后状态：approve → 1 处理中（已入队打款）/ reject → 2 已驳回", example = "1")
		public Integer status;

		@Schema(description = "审核时间（Unix 秒，整数）", example = "1700000000")
		public Integer audit_time;

		@Schema(description = "审核人（JWT mobile；缺失为空串）", example = "13800138000")
		public String auditor;

		@Schema(description = "审核备注（入参 remark；null 为空串）", example = "资料齐全，通过")
		public String audit_remark;
	}
}