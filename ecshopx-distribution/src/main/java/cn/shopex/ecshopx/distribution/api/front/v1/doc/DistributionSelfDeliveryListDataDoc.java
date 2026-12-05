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
 * 仅 OpenAPI 文档；自配送列表 data（恒 2 键 total_count Long/list）。ids 空 → 查全部 self_delivery_staff（≤500 created DESC）；total_count 为 count 可超 500。
 */
@Schema(name = "DistributionSelfDeliveryListData")
public class DistributionSelfDeliveryListDataDoc {

	@Schema(description = "账号总数", example = "1")
	public Long total_count;

	@Schema(description = "账号行数组")
	@ArraySchema(schema = @Schema(implementation = DistributionSelfDeliveryStaffRowDoc.class))
	public List<Object> list;
}
