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
 * 仅 OpenAPI 文档；自提点取消关联门店成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * PickupLocationController:996-998）。data 恒 1 键 status=true。
 * 副作用：将匹配 company_id + 店铺范围 + id IN + rel_distributor_id 的行的 rel_distributor_id 置 0（无匹配也成功）。
 * @Activated(routeAlias="pickuplocation.reldistributor.cancel")。
 */
@Schema(name = "DistributionPickupLocationCancelRelSuccessEnvelope")
public class DistributionPickupLocationCancelRelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "取消关联结果（恒 1 键）")
	public DistributionPickupLocationCancelRelDataDoc data;

	@Schema(name = "DistributionPickupLocationCancelRelData")
	public static class DistributionPickupLocationCancelRelDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}