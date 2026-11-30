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
 * 仅 OpenAPI 文档；申请提现成功信封，对应运行时
 * {@code ApiResult.ok(Map.of("apply_id", saved.getId(), "status", saved.getStatus(), "amount", saved.getAmount()))}。
 */
@Schema(name = "BsPayWithdrawApplySuccessEnvelope")
public class BsPayWithdrawApplySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建提现申请（3 键）")
	public BsPayWithdrawApplyDataDoc data;

	@Schema(name = "BsPayWithdrawApplyData")
	public static class BsPayWithdrawApplyDataDoc {

		@Schema(description = "提现申请 id（bspay_withdraw_apply 主键）", example = "1")
		public Long apply_id;

		@Schema(description = "申请状态（新建恒 0 待审核；后续 1/3 处理中、4 成功）", example = "0")
		public Integer status;

		@Schema(description = "申请金额（分；入参元 ×100 向下取整）", example = "10000")
		public Integer amount;
	}
}