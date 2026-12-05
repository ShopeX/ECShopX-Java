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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；全部门店 data（恒 4 键 total_count/list/tagList/filter）。**total_count 恒 0**（setSearchCount(false)，分页仅约束查询）；tagList 恒 []。查询固定 distributor_self=0 且 is_valid=true；sort_type=5 → first_letter ASC + distributor_id DESC，否则 created DESC + distributor_id DESC；pageSize≤0 → 不分页全量。
 */
@Schema(name = "DistributionMinimalShopData")
public class DistributionMinimalShopDataDoc {

	@Schema(description = "恒 0（响应契约，非真实总数）", example = "0")
	public Long total_count;

	@Schema(description = "精简行数组（4 键）")
	@ArraySchema(schema = @Schema(implementation = DistributionMinimalShopRowDoc.class))
	public List<Object> list;

	@Schema(description = "恒空数组")
	public List<Object> tagList;

	@Schema(description = "查询条件回显（固定 3 键 + 条件 4 键）")
	public DistributionMinimalShopFilterDoc filter;
}
