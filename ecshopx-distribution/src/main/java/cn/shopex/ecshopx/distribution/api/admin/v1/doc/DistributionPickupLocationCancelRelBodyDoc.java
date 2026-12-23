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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；自提点取消关联门店请求体（{@code @FlexibleBody CancelRelDistributorRequest}，PickupLocationController:946-999）。
 * id 必填（自提点 ID 列表，空/含 null → 422「自提点id必填」）；rel_distributor_id 必填（取消关联的店铺 ID 条件；null → 422「店铺id必填」）；
 * distributor_id 可选（distributor 操作员店铺范围）。country_code 可选（Admin 统一请求体携带，不落库）。
 * 副作用：将匹配 company_id + 店铺范围 + id IN + rel_distributor_id 的行的 rel_distributor_id 置 0。
 */
@Schema(name = "DistributionPickupLocationCancelRelBody")
public class DistributionPickupLocationCancelRelBodyDoc {

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "自提点 ID"),
			arraySchema = @Schema(description = "自提点 ID 列表（必填，接受单值/数组；空/含 null → 422「自提点id必填」）"))
	public List<Long> id;

	@Schema(description = "取消关联的店铺 ID 条件（必填；null → 422「店铺id必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Long rel_distributor_id;

	@Schema(description = "店铺 ID（可选；distributor 操作员店铺范围，query distributor_id 优先）", nullable = true, example = "1")
	public Long distributor_id;

	@Schema(description = "国家/地区编码（可选；Admin 统一请求体携带，不落库）", nullable = true, example = "zh-CN")
	public String country_code;
}