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


package cn.shopex.ecshopx.deposit.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；预存款流水分页 data（恒 2 键 total_count/list；无 pagers 包装）。查询固定 company_id+user_id（JWT）+ trade_status=SUCCESS；outin_type=outcome → trade_type=consume，其他非空 → !=consume；time_start DESC。
 */
@Schema(name = "DepositTradeListData")
public class DepositTradeListDataDoc {

	@Schema(description = "总条数（分页 total）", example = "1")
	public Long total_count;

	@Schema(description = "流水行数组（25 键 camelCase）")
	@ArraySchema(schema = @Schema(implementation = DepositTradeListRowDoc.class))
	public List<Object> list;
}
