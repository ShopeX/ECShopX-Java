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
 * 仅 OpenAPI 文档；审核提现申请请求体，镜像运行时 DTO {@code WithdrawAuditBody}
 * （{@code @FlexibleBody WithdrawAuditBody}，必填）。
 * 证据：{@code WithdrawController.audit}（validateWithdrawAuditBody）→
 * {@code WithdrawApplyService.auditWithdraw}。
 */
@Schema(
		name = "BsPayWithdrawAuditBody",
		description = "审核提现请求体（apply_id/action 必填，remark 可选；JSON 与表单/同名 query 等价；未知键导致解析失败）")
public class BsPayWithdrawAuditBodyDoc {

	@Schema(
			description =
					"提现申请 id（Long，须 >0，否则「申请ID必填且必须为整数」；查无报「提现申请记录不存在」，"
							+ "跨公司报「无权操作该提现申请」HTTP 200+403）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long apply_id;

	@Schema(
			description =
					"审核操作（trim 后仅 approve 通过 / reject 驳回，其他值报「审核操作必填且只能为approve或reject」；"
							+ "approve → status=1 并入队异步打款，reject → status=2）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "approve")
	public String action;

	@Schema(
			description = "审核备注（可选；长度 ≤500 字符否则「审核备注不能超过500个字符」；null 落库为空串；不 trim）",
			example = "资料齐全，通过")
	public String remark;
}