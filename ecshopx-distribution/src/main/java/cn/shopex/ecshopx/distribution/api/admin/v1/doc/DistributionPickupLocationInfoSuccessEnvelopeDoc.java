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
 * 仅 OpenAPI 文档；获取自提点详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * PickupLocationController:163）。data 两形态：命中 → 自提点行（DistributionPickupLocationInfoRow，18 键）；未命中 → []（空数组）。
 * 只读查询。@Activated(routeAlias="pickuplocation.info.get")。
 */
@Schema(name = "DistributionPickupLocationInfoSuccessEnvelope")
public class DistributionPickupLocationInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "自提点详情（命中 → 18 键行；未命中 → []）",
			oneOf = {
				DistributionPickupLocationInfoRowDoc.class,
				DistributionPickupLocationInfoEmptyArrayDoc.class
			})
	public Object data;
}