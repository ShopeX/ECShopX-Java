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
 * 仅 OpenAPI 文档；更新自提点成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * PickupLocationController:361）。data 即更新后的自提点行（复用 DistributionPickupLocationInfoRow，18 键；
 * PickupLocationCreateService.toResponseMap:253-293）。
 * 副作用：按 company_id + distributorScopeId + id 更新 distribution_pickup_location（含地理编码 lng/lat）；不存在/0 行 → 422。
 * @Activated(routeAlias="pickuplocation.update")。
 */
@Schema(name = "DistributionPickupLocationUpdateSuccessEnvelope")
public class DistributionPickupLocationUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后的自提点行（18 键）")
	public DistributionPickupLocationInfoRowDoc data;
}