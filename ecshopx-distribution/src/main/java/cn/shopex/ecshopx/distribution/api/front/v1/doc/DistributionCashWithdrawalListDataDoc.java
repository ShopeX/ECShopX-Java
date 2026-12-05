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
 * 仅 OpenAPI 文档；提现申请分页 data（恒 2 键 total_count/list）。**total_count 为 int（(int) page.getTotal() 强转）**。查询固定 JWT company_id+user_id，created DESC。
 */
@Schema(name = "DistributionCashWithdrawalListData")
public class DistributionCashWithdrawalListDataDoc {

	@Schema(description = "总条数（int）", example = "1")
	public Integer total_count;

	@Schema(description = "提现单行数组（14 键）")
	@ArraySchema(schema = @Schema(implementation = DistributionCashWithdrawalListRowDoc.class))
	public List<Object> list;
}
