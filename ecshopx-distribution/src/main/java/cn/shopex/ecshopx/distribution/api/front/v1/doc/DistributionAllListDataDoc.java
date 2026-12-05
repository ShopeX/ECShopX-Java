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
 * 仅 OpenAPI 文档；店铺全量列表 data（恒 2 键 total_count int/list）。geo 启用（lng/lat 均传非 0 可解析）→ haversine 距离过滤（delivery_distance>0 时 distance≤delivery_distance）；无 ORDER BY（DB 自然序）LIMIT/OFFSET 分页。
 */
@Schema(name = "DistributionAllListData")
public class DistributionAllListDataDoc {

	@Schema(description = "总条数（int）", example = "1")
	public Integer total_count;

	@Schema(description = "店铺行数组（79 键 + 条件 distance/*_lang）")
	@ArraySchema(schema = @Schema(implementation = DistributionAllListRowDoc.class))
	public List<Object> list;
}
