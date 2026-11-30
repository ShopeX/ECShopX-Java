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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存距离配置成功信封（**标准 ApiResult**，{@code ApiResult.ok({distance})}，
 * DistributorController:1739）。data 恒 1 键 distance（回显：整数 Integer 或小数 String）。
 * 副作用（{@code DistributorDeliveryDistanceUpdateService.setDistance}）：按 company_id/merchant/店铺作用域批量更新配送距离。
 */
@Schema(name = "DistributionDistanceSetSuccessEnvelope")
public class DistributionDistanceSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 1 键）")
	public DistributionDistanceSetDataDoc data;

	@Schema(name = "DistributionDistanceSetData")
	public static class DistributionDistanceSetDataDoc {

		@Schema(description = "配送距离回显（整数 Integer 或小数 String）", example = "5")
		public Object distance;
	}
}