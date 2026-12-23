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
 * 仅 OpenAPI 文档；自提点关联门店请求体（{@code @FlexibleBody RelDistributorRequest}，PickupLocationController:771-824）。
 * id 必填（自提点 ID 列表，自定义反序列化接受单值/数组；空/含 null → 422「自提点id必填」）；
 * rel_distributor_id 必填（关联店铺 ID；null → 422「店铺id必填」）；distributor_id 可选（distributor 操作员店铺范围）。
 * country_code 可选（Admin 统一请求体携带，仅避免反序列化失败，不落库）。
 * distributor 操作员 scope≠rel → 422「仅允许关联当前店铺」。
 */
@Schema(name = "DistributionPickupLocationRelBody")
public class DistributionPickupLocationRelBodyDoc {

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "自提点 ID"),
			arraySchema = @Schema(description = "自提点 ID 列表（必填，接受单值/数组；空/含 null → 422「自提点id必填」）"))
	public List<Long> id;

	@Schema(description = "关联店铺 ID（必填；null → 422「店铺id必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Long rel_distributor_id;

	@Schema(description = "店铺 ID（可选；distributor 操作员店铺范围，query distributor_id 优先）", nullable = true, example = "1")
	public Long distributor_id;

	@Schema(description = "国家/地区编码（可选；Admin 统一请求体携带，不落库）", nullable = true, example = "zh-CN")
	public String country_code;
}