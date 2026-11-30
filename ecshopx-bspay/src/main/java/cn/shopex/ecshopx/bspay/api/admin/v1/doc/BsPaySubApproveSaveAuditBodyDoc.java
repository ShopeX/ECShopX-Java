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
 * 仅 OpenAPI 文档；斗拱子商户审批保存请求体（{@code BsPaySubUserSaveAuditService.saveAudit} 消费的 6 键）。
 * 仅取 @FlexibleBody body（不合并 query）。APPROVED 走汇付同步进件/绑卡，其余值按驳回处理。
 */
@Schema(name = "BsPaySubApproveSaveAuditBody", description = "审批保存入参（6 键；status/id/split_ledger_info 必填）")
public class BsPaySubApproveSaveAuditBodyDoc {

	@Schema(
			description = "审批结论（必填非空白，否则「参数错误」）：APPROVED 通过（触发汇付进件）；其余值（如 REJECT）按驳回写 audit_state=B",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "APPROVED")
	public String status;

	@Schema(
			description = "入网申请记录 id（必填整数；缺失/空白/非整数/查无均报「未找到用户进件信息」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object id;

	@Schema(
			description =
					"分账配置（必填；对象或 JSON 对象字符串，否则「参数错误」）。消费键：headquarters_proportion 总部分账比例、"
							+ "dealer_proportion 经销商比例、merchant_proportion 商户比例（数值/数字字符串，非法按 0）；"
							+ "校验：总部+经销（优先）或总部+商户 ≤100 否则「分账占比合必须小于等于100%」，仅总部 ≤100 否则"
							+ "「分账占比必须小于等于100%」。APPROVED+distributor 时整包序列化写店铺 bspay_split_ledger_info",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "{\"headquarters_proportion\":\"10\",\"dealer_proportion\":\"0\",\"merchant_proportion\":\"5\"}")
	public Object split_ledger_info;

	@Schema(description = "审批意见（可选；写入申请 comments 与驳回时 KYC 主体 audit_desc）", example = "资料齐全，通过")
	public String comments;

	@Schema(
			description = "操作者类型（可选；APPROVED 且值为 distributor 时更新店铺分账配置，此时 save_id 必填）",
			example = "distributor")
	public String operator_type;

	@Schema(
			description =
					"店铺 id（APPROVED+distributor 时键必填否则「参数错误」；null 匹配 distributor_id IS NULL 行；"
							+ "标量须整数（布尔/数组/对象/小数/非数字字符串报「参数错误」））",
			example = "1")
	public Object save_id;
}