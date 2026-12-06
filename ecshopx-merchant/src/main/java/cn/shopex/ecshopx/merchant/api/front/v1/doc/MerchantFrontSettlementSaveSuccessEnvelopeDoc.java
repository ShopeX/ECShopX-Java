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
 * 仅 OpenAPI 文档；H5 保存商户入驻信息成功信封（**非标准 ApiResult：恒 {data:{status:true}}，无 code/msg**）。
 * 副作用：merchant_settlement_apply 按 step 字段集更新（updated=now；敏感字段加密）；
 * step3 置 disabled=false（审核失败态回置 audit_status=1）；审核中态 step1/2 置 disabled=true；
 * 进度解析含副作用（progressService）；可能自动新建申请行（会员 JWT 首次）。
 */
@Schema(name = "MerchantFrontSettlementSaveSuccessEnvelope", description = "保存入驻信息成功（恒 {data:{status:true}}）")
public class MerchantFrontSettlementSaveSuccessEnvelopeDoc {

	@Schema(description = "保存结果（恒 1 键）")
	public MerchantFrontSettlementSaveDataDoc data;

	@Schema(name = "MerchantFrontSettlementSaveData")
	public static class MerchantFrontSettlementSaveDataDoc {

		@Schema(description = "恒 true", example = "true")
		public Boolean status;
	}
}
