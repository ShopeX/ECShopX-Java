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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；商城门店统计数据成功信封（**聚合分支**：staff 多门店 distributor_ids 列表，
 * 或 merchant operator_type 且 distributor_id=all）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", inner))}（DistributorDataController:92）——
 * **Dingo 信封仅 data 键，无 code/msg**。inner **恒 1 键 list（无 total_count）**
 * （{@code AdminDistributorDataReadService.getDistributorDataList}:146-172）。
 * 行键由 SQL 固定（DistributorDataMapper.xml aggregatedSelectColumns，GROUP BY count_date 升序）：
 * count_date/company_id + 11 个 SUM 聚合列；count_date 经 normalizeAggregatedRow 格式化为 ISO，
 * 其余键透传（SUM 结果为数值，JDBC 可能返回 BigDecimal/Long）。
 */
@Schema(name = "DatacubeDistributorDataAggregatedSuccessEnvelope")
public class DatacubeDistributorDataAggregatedSuccessEnvelopeDoc {

	@Schema(description = "统计数据（Dingo 信封，仅 data 键；聚合分支无 total_count）")
	public DatacubeDistributorDataAggregatedDataDoc data;

	@Schema(name = "DatacubeDistributorDataAggregatedData")
	public static class DatacubeDistributorDataAggregatedDataDoc {

		@Schema(description = "聚合统计行（GROUP BY count_date 升序；无 total_count）")
		public List<DatacubeDistributorDataAggregatedRowDoc> list;
	}

	@Schema(
			name = "DatacubeDistributorDataAggregatedRow",
			description = "聚合统计行（恒 13 键，SQL aggregatedSelectColumns 固定）")
	public static class DatacubeDistributorDataAggregatedRowDoc {

		@Schema(description = "统计日期（ISO yyyy-MM-dd，GROUP BY 键）", example = "2026-11-29")
		public String count_date;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "新增会员数（SUM 聚合，数值）", example = "3")
		public Object member_count;

		@Schema(description = "售后数（SUM 聚合，数值）", example = "0")
		public Object aftersales_count;

		@Schema(description = "退款数（SUM 聚合，数值）", example = "0")
		public Object refunded_count;

		@Schema(description = "支付金额（SUM 聚合，数值）", example = "10000")
		public Object amount_payed_count;

		@Schema(description = "积分支付金额（SUM 聚合，数值）", example = "0")
		public Object amount_point_payed_count;

		@Schema(description = "订单数（SUM 聚合，数值）", example = "5")
		public Object order_count;

		@Schema(description = "积分订单数（SUM 聚合，数值）", example = "0")
		public Object order_point_count;

		@Schema(description = "已支付订单数（SUM 聚合，数值）", example = "4")
		public Object order_payed_count;

		@Schema(description = "积分已支付订单数（SUM 聚合，数值）", example = "0")
		public Object order_point_payed_count;

		@Schema(description = "GMV（SUM 聚合，数值）", example = "12000")
		public Object gmv_count;

		@Schema(description = "积分 GMV（SUM 聚合，数值）", example = "0")
		public Object gmv_point_count;
	}
}