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

package cn.shopex.ecshopx.merchant.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 商户入驻审核结果成功信封（标准 ApiResult，front MerchantController.getSettlementApplyAuditstatus）。
 * 证据：{@code MerchantWxappSettlementApplyAuditstatusService.build}——detail 取 audit_status/audit_memo →
 * **audit_status=2（过审）时附加登录信息**：主操作员 mobile 恒在；**密码为空时生成 6 位随机明文并写库（password 条件键，仅首次）**。
 * data 2 固定键 + 过审 mobile + 条件 password。
 * 副作用（过审且密码空时）：operators.password bcrypt 写入；会员通道可能自动新建申请行。
 */
@Schema(name = "MerchantFrontAuditstatusSuccessEnvelope")
public class MerchantFrontAuditstatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "审核结果（2 固定键 + 过审登录信息）")
	public MerchantFrontAuditstatusDataDoc data;

	@Schema(name = "MerchantFrontAuditstatusData")
	public static class MerchantFrontAuditstatusDataDoc {

		@Schema(description = "审核状态（String：1 审核中 / 2 通过 / 3 失败；null → \"\"）", example = "2")
		public String audit_status;

		@Schema(description = "审核备注（null → \"\"）", example = "")
		public String audit_memo;

		@Schema(description = "主操作员手机号（**条件键：仅 audit_status=2 出现**）", example = "13800138000")
		public String mobile;

		@Schema(description = "**条件键：仅过审且操作员密码为空时出现**——生成的 6 位随机明文初始密码（同时写库，仅首次）", example = "123456")
		public String password;
	}
}
