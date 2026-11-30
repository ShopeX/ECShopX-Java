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
 * 仅 OpenAPI 文档；用户对象审核状态成功信封，对应
 * {@code BsPayUserAuditStateService.getAuditState}：无申请时 3 键 {audit_state:"D",audit_desc:"待提交",
 * ent_type_options}；有申请时 6 键（映射态 + update_time/updated/user_type）。schema 独立命名。
 */
@Schema(name = "BsPayUserAuditStateSuccessEnvelope")
public class BsPayUserAuditStateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "审核状态（无申请 3 键 / 有申请 6 键）")
	public BsPayUserAuditStateDataDoc data;

	@Schema(
			name = "BsPayUserAuditStateData",
			description = "审核状态 data（无申请仅 audit_state/audit_desc/ent_type_options 3 键，其余 3 键不出现）")
	public static class BsPayUserAuditStateDataDoc {

		@Schema(
				description =
						"审核状态：**无申请固定 \"D\"（待提交）**；有申请为映射态——库值 0/A（忽略大小写）→A 审核中，"
								+ "B/C/D→B 失败或未完成，E→C 成功，其余（含查无进件的空串）→A",
				example = "C")
		public String audit_state;

		@Schema(
				description = "审核描述（无申请固定「待提交」；有申请取进件表 audit_desc，null → \"\"）",
				example = "")
		public String audit_desc;

		@Schema(
				description = "申请单更新时间（entry_apply.updated 的 Unix 秒字符串；null → null；仅有申请时出现）",
				nullable = true,
				example = "1700000000")
		public String update_time;

		@Schema(
				description = "进件记录更新时间（user_ent/user_indv.updated 的 Unix 秒字符串；查无进件 null；仅有申请时出现）",
				nullable = true,
				example = "1700000000")
		public String updated;

		@Schema(description = "进件类型 ent/indv（entry_apply.user_type 原值；仅有申请时出现）", example = "ent")
		public String user_type;

		@Schema(
				description = "公司类型选项（固定 8 键字典：1 政府机构 … 8 集体经济；两种形态均返回）",
				example =
						"{\"1\":\"政府机构\",\"2\":\"国营企业\",\"3\":\"私营企业\",\"4\":\"外资企业\","
								+ "\"5\":\"个体工商户\",\"6\":\"其它组织\",\"7\":\"事业单位\",\"8\":\"集体经济\"}")
		public Object ent_type_options;
	}
}