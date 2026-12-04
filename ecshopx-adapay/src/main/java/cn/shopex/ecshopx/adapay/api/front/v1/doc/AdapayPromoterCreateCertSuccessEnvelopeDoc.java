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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新建分销员认证成功响应（**非标准 ApiResult：仅 {data:{status:true}}**）。
 * **status=true 不代表 AdaPay 开户成功**：远端失败仅落库 audit_state=C（会员失败）/D（结算失败）+ audit_desc=远端 error_msg，仍返回成功；结果须查 GET cert。
 * 副作用：事务插入 adapay_member（audit_state=0）+ adapay_settle_account；出站 savePersonMember + createSettleAccount（settle-outbound-base-url 未配置 → 本地模拟 succeeded，settle_account_id=local_settle_account）；按结果更新 audit_state D→E 或 C/D。**无 promoter 前置校验（与 GET 不同）**。
 */
@Schema(name = "AdapayPromoterCreateCertSuccessEnvelope")
public class AdapayPromoterCreateCertSuccessEnvelopeDoc {

	@Schema(description = "恒 {status:true}")
	public AdapayPromoterCertOpStatusDoc data;
}
