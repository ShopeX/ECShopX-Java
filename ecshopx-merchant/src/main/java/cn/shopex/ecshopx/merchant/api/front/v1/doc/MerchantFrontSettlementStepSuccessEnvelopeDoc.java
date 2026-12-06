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
 * 仅 OpenAPI 文档；H5 商户入驻当前步骤成功信封（标准 ApiResult，front MerchantController.getSettlementApplyStep）。
 * 证据：{@code MerchantSettlementApplyProgressService.resolveProgressStepWithSideEffects}——
 * data 恒 1 键 step（Integer）：未禁用 → 4（**未同意协议时补写 agree_agreement，副作用**）；
 * 有 license_url → 3；settled_type+类目齐 → 2；否则 1。
 * 申请行缺失/跨公司 → 422 获取账号信息失败。会员通道可能自动新建申请行。
 */
@Schema(name = "MerchantFrontSettlementStepSuccessEnvelope")
public class MerchantFrontSettlementStepSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "当前步骤（恒 1 键）")
	public MerchantFrontSettlementStepDataDoc data;

	@Schema(name = "MerchantFrontSettlementStepData")
	public static class MerchantFrontSettlementStepDataDoc {

		@Schema(description = "当前步骤（Integer：1 类型类目未填 / 2 执照未填 / 3 未提交 / 4 已提交）", example = "1")
		public Integer step;
	}
}
