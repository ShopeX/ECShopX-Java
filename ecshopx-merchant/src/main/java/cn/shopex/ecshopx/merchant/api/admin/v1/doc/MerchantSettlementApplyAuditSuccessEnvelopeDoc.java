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
 * 仅 OpenAPI 文档；审核商户入驻申请成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * MerchantSettlementApplyController.auditData:397）。data 恒 1 键 status（布尔，固定 true）。
 * 服务（@Transactional rollbackFor=Exception）：申请查无 → 422「入驻申请查询失败」；非审核中（audit_status≠1）→ 422「入驻申请当前无需审核」；
 * **audit_status=2（通过）**：INSERT merchant（复制申请字段；email/contract_url 空串、settled_succ_sendsms=1、disabled=false）
 * + 多语言写入（merchant_name，Accept-Language 生效）+ 创建商户主账号（无密码）+ 异步成功短信（ASYNC+REDIS sms 队列）；
 * **audit_status=3（驳回）**：异步驳回短信；
 * UPDATE merchant_settlement_apply SET audit_status/audit_goods/updated（+audit_memo 键存在时）WHERE **company_id=JWT** AND id；0 行 → 422「未查询到更新数据」。
 * 通用异常包装为 ResourceException（e.getMessage() 或「操作失败」）→ 嵌入 422（动态文案）。
 * 操作日志 addLogs（异常吞掉）。@Activated(routeAlias="merchant.settlement.apply.audit")。
 */
@Schema(name = "MerchantSettlementApplyAuditSuccessEnvelope")
public class MerchantSettlementApplyAuditSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "审核结果（恒 1 键）")
	public MerchantSettlementApplyAuditDataDoc data;

	@Schema(name = "MerchantSettlementApplyAuditData")
	public static class MerchantSettlementApplyAuditDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}