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
 * 仅 OpenAPI 文档；商城门店统计数据成功信封（**单门店分支**：distributor_id 解析为 Long）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", inner))}（DistributorDataController:92）——
 * **Dingo 信封仅 data 键，无 code/msg**。inner 恒 2 键 total_count（Integer）+ list
 * （{@code AdminDistributorDataReadService.getDistributorDataList}:174-197）。
 * list 固定第 1 页、每页 90、count_date 升序；行恒 16 键（toDistributorRow:235-256）。
 * merchant operator_type 额外按 JWT merchant_id 过滤。
 */
@Schema(name = "DatacubeDistributorDataSingleSuccessEnvelope")
public class DatacubeDistributorDataSingleSuccessEnvelopeDoc {

	@Schema(description = "统计数据（Dingo 信封，仅 data 键）")
	public DatacubeDistributorDataSingleDataDoc data;

	@Schema(name = "DatacubeDistributorDataSingleData")
	public static class DatacubeDistributorDataSingleDataDoc {

		@Schema(description = "全量条数（selectCount，**Integer**；list 固定截取前 90 条）", example = "7")
		public Integer total_count;

		@Schema(description = "统计行（count_date 升序；固定第 1 页、每页 90）")
		public List<DatacubeDistributorDataSingleRowDoc> list;
	}

	@Schema(name = "DatacubeDistributorDataSingleRow", description = "门店统计行（恒 16 键）")
	public static class DatacubeDistributorDataSingleRowDoc {

		@Schema(description = "统计行 id", example = "1")
		public Long id;

		@Schema(description = "统计日期（ISO yyyy-MM-dd，可 null）", example = "2026-11-29")
		public String count_date;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "门店（分销员）id", example = "1")
		public Long distributor_id;

		@Schema(description = "新增会员数（null 归 0）", example = "3")
		public Integer member_count;

		@Schema(description = "售后数（null 归 0）", example = "0")
		public Integer aftersales_count;

		@Schema(description = "退款数（null 归 0）", example = "0")
		public Integer refunded_count;

		@Schema(description = "支付金额（分，null 归 0）", example = "10000")
		public Long amount_payed_count;

		@Schema(description = "积分支付金额（null 归 0）", example = "0")
		public Long amount_point_payed_count;

		@Schema(description = "订单数（null 归 0）", example = "5")
		public Integer order_count;

		@Schema(description = "积分订单数（null 归 0）", example = "0")
		public Integer order_point_count;

		@Schema(description = "已支付订单数（null 归 0）", example = "4")
		public Integer order_payed_count;

		@Schema(description = "积分已支付订单数（null 归 0）", example = "0")
		public Integer order_point_payed_count;

		@Schema(description = "GMV（分，null 归 0）", example = "12000")
		public Long gmv_count;

		@Schema(description = "积分 GMV（null 归 0）", example = "0")
		public Long gmv_point_count;

		@Schema(description = "商户 id（null 归 0）", example = "0")
		public Long merchant_id;
	}
}