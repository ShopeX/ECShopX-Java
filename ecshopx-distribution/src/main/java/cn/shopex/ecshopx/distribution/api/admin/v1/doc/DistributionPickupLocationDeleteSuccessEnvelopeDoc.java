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
 * 仅 OpenAPI 文档；删除自提点成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * PickupLocationController:248-258）。data 恒 1 键 status=true。
 * 路径 id 空白/非数字/非正 → 视为无匹配主键，**仍返回 status:true**（不报客户端错误）；命中则按 company_id + 店铺范围 + id 删除（无存在性校验）。
 * 副作用：删除 distribution_pickup_location 行。@Activated(routeAlias="pickuplocation.delete")。
 */
@Schema(name = "DistributionPickupLocationDeleteSuccessEnvelope")
public class DistributionPickupLocationDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public DistributionPickupLocationDeleteDataDoc data;

	@Schema(name = "DistributionPickupLocationDeleteData")
	public static class DistributionPickupLocationDeleteDataDoc {

		@Schema(description = "固定 true（无匹配主键也 true）", example = "true")
		public Boolean status;
	}
}