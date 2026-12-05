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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商家可用性 data（恒 1 键 status Boolean）。判定：distributor_id=0 → true；店铺无 → 422；merchant_id null/0 或商家行无 → true；否则 !merchant.disabled。
 */
@Schema(name = "DistributionMerchantIsvaildData")
public class DistributionMerchantIsvaildDataDoc {

	@Schema(description = "商家是否可用（未关联商家恒 true）", example = "true")
	public Boolean status;
}
