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
 * 仅 OpenAPI 文档；获取距离配置成功信封（**标准 ApiResult**，{@code ApiResult.ok({distance})}，
 * DistributorController:1397）。data 恒 1 键 distance（Integer，配送距离）。
 * distributor_id 必填单个（query distributor_id/distributor_id[] + json body 合并；多个 → 422 只能查看单个店铺的配送距离；
 * 空/非数值/≤0 → 422 店铺ID必填）。
 */
@Schema(name = "DistributionDistanceGetSuccessEnvelope")
public class DistributionDistanceGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "距离配置（恒 1 键）")
	public DistributionDistanceGetDataDoc data;

	@Schema(name = "DistributionDistanceGetData")
	public static class DistributionDistanceGetDataDoc {

		@Schema(description = "配送距离", example = "5")
		public Integer distance;
	}
}