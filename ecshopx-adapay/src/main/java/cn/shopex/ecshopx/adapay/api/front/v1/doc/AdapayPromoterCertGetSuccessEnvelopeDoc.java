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
 * 仅 OpenAPI 文档；获取分销员认证信息成功响应（**非标准 ApiResult：仅 {data:...} 一个键，无 code/msg**）。
 * 前置：JWT company_id>0 + user_id 有效 + promoter 表存在本租户行（否则 422 非推广员不能分销员认证）。只读无副作用。
 */
@Schema(name = "AdapayPromoterCertGetSuccessEnvelope")
public class AdapayPromoterCertGetSuccessEnvelopeDoc {

	@Schema(description = "认证信息（6 或 7 键；见 AdapayPromoterCertInfo）")
	public AdapayPromoterCertInfoDoc data;
}
