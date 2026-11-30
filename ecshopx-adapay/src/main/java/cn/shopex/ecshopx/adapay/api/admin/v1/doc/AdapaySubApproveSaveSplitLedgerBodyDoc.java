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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；子商户审批保存分账信息请求字段（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code AdapaySubMerchantSaveSplitLedgerService.saveSplitLedger} 读取的 7 键。
 */
@Schema(
		name = "AdapaySubApproveSaveSplitLedgerBody",
		description = "审批保存分账字段（JSON 或 form 双通道）；5 键必填；校验失败 HTTP 200 + Dingo 422")
public class AdapaySubApproveSaveSplitLedgerBodyDoc {

	@Schema(
			description = "入网申请记录 id（adapay_entry_apply.id）；必填正整数；查无报「未找到该申请记录」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object id;

	@Schema(
			description =
					"分账落库目标 id：apply_type=dealer → operators.operator_id；distributor → "
							+ "distribution_distributor.distributor_id；必填正整数",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object save_id;

	@Schema(
			description = "审批结论：APPROVED 通过 / REJECT 拒绝；必填（其余值「status 取值无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"APPROVED", "REJECT"},
			example = "APPROVED")
	public String status;

	@Schema(
			description = "申请类型：dealer / distributor；必填（其余值「apply_type 取值无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"dealer", "distributor"},
			example = "distributor")
	public String apply_type;

	@Schema(
			description =
					"分账信息；必填且须为 JSON 对象**字符串**（非字符串/非对象「分账信息格式错误」）。"
							+ "固定键 dealer_proportion / headquarters_proportion（百分数）：dealer>0 时两者合计≤100"
							+ "（「分账占比合必须小于等于100%」），否则 hq≤100（「分账占比必须小于等于100%」）；"
							+ "其余键（如 adapay_fee_mode）原文落库透传",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "{\"dealer_proportion\":10,\"headquarters_proportion\":90}")
	public String split_ledger_info;

	@Schema(description = "审批备注；REJECT 时写入会员审核描述；可选", example = "")
	public String comments;

	@Schema(
			description = "是否短信提醒；truthy 时向会员手机号发送入网结果短信；并写 Redis last_is_sms；可选",
			example = "1")
	public String is_sms;
}