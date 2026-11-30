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
 * 仅 OpenAPI 文档；成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code AdapayMemberGetAuditStateService.getAuditState}：
 * 查无会员 2 键 {audit_state:D,audit_desc:待提交}；有记录 5 键）。
 */
@Schema(name = "AdapayMemberAuditStateSuccessEnvelope")
public class AdapayMemberAuditStateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "审核状态（查无会员时仅 audit_state/audit_desc 两键）")
	public AdapayMemberAuditStateDataDoc data;

	@Schema(name = "AdapayMemberAuditStateData")
	public static class AdapayMemberAuditStateDataDoc {

		@Schema(
				description =
						"外部展示审核态：库值 0/A→A 审核中；B/C/D→B 失败；E→C 成功；其余→A；"
								+ "查无会员固定 D（待提交）",
				example = "C")
		public String audit_state;

		@Schema(description = "审核描述（库值原样；查无会员固定「待提交」）", nullable = true, example = "审核通过")
		public String audit_desc;

		@Schema(description = "更新时间（Unix 秒；条件键：有会员记录才出现）", nullable = true, example = "1700000000")
		public Integer update_time;

		@Schema(description = "会员类型 person / corp（条件键：有会员记录才出现）", example = "corp")
		public String member_type;

		@Schema(description = "是否可进入结算中心（条件键：有会员记录才出现；库值原样）", nullable = true, example = "true")
		public Boolean valid;
	}
}