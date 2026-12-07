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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；已投诉导购员列表成功信封（salesperson front
 * SalespersonController.getSalespersonComplaintsList → SalespersonComplaintsListService
 * → SalemanCustomerComplaintSwgRowConverter.toRow）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", data)} —— **只有 data，无 code/msg**。
 *
 * <p>data 恒 **2 键 {total_count, list}**；total_count 为 **Integer**（long 强转）。
 * 查询限定 **user_id + company_id**（只看自己的投诉），**created DESC**；
 * total_count=0 时提前返回 {@code {total_count:0, list:[]}}。
 *
 * <p>行结构与「提交投诉」「投诉详情」**同一转换器**（21 键）。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "SalespersonFrontComplaintsListSuccessEnvelope",
		description = "已投诉导购员列表成功信封（**外层只有 data**；data 恒 2 键，行 21 键）")
public class SalespersonFrontComplaintsListSuccessEnvelopeDoc {

	@Schema(description = "投诉分页（恒 2 键）")
	public SalespersonFrontComplaintsListDataDoc data;

	@Schema(name = "SalespersonFrontComplaintsListData", description = "投诉分页数据（2 键）")
	public static class SalespersonFrontComplaintsListDataDoc {

		@Schema(description = "本人投诉总数（**Integer**；user_id + company_id）", example = "2")
		public Integer total_count;

		@Schema(description = "投诉记录（21 键，created DESC；无数据 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "投诉记录（21 键，created DESC；无数据 → []）"),
				schema = @Schema(
						implementation =
								SalespersonFrontComplaintsCreateSuccessEnvelopeDoc
										.SalespersonFrontComplaintsCreateDataDoc.class))
		public List<SalespersonFrontComplaintsCreateSuccessEnvelopeDoc.SalespersonFrontComplaintsCreateDataDoc> list;
	}
}