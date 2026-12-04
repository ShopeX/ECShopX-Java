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
 * 仅 OpenAPI 文档；编辑分销员认证成功响应（**仅 {data:{status:true}}**；远端失败也返回成功，结果落 audit_state）。
 * 副作用：事务重置 member（audit_state=0/audit_desc 空）+ 最新结算行四字段；出站 savePersonMember（原 audit_state E/D → Member.update，否则 Member.create）→ 旧 settle_account_id 非空非 0 先删（失败且 error_code≠account_not_exists → D 终止）→ createSettleAccount → E/D/C。
 */
@Schema(name = "AdapayPromoterUpdateCertSuccessEnvelope")
public class AdapayPromoterUpdateCertSuccessEnvelopeDoc {

	@Schema(description = "恒 {status:true}")
	public AdapayPromoterCertOpStatusDoc data;
}
