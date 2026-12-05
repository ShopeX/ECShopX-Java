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
 * 仅 OpenAPI 文档；附近自提点 data（恒 2 键 total_count Long/list）。total=自提点数（LIMIT 100 内）+ 店铺地址行 1；nostores 购物车空/无总店 → {total_count:0,list:[]}。
 */
@Schema(name = "DistributionPickupData")
public class DistributionPickupDataDoc {

	@Schema(description = "总条数（含店铺地址行）", example = "2")
	public Long total_count;

	@Schema(description = "自提点行数组（首行可为店铺地址合成行）")
	@ArraySchema(schema = @Schema(implementation = DistributionPickupRowDoc.class))
	public List<Object> list;
}
