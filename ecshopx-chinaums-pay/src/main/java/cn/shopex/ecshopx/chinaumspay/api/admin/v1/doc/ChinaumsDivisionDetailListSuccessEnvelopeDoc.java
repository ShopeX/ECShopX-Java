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

package cn.shopex.ecshopx.chinaumspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；分账单详情列表成功信封，对应 {@code DivisionDetailListService.query}：
 * 顶层仅 {data:{total_count,list}}（无 code/msg 包装）；行 12 键（chinaumspay_division_detail 实体直映射），
 * id 倒序；无匹配 {total_count:0,list:[]}。
 */
@Schema(name = "ChinaumsDivisionDetailListSuccessEnvelope")
public class ChinaumsDivisionDetailListSuccessEnvelopeDoc {

	@Schema(description = "分页结果（total_count + list 两键）")
	public ChinaumsDivisionDetailListDataDoc data;

	@Schema(name = "ChinaumsDivisionDetailListData")
	public static class ChinaumsDivisionDetailListDataDoc {

		@Schema(description = "匹配总数（全量计数，不受分页影响）", example = "1")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = ChinaumsDivisionDetailListRowDoc.class),
				arraySchema = @Schema(description = "分账明细行（12 键；id 倒序；无匹配为 []）"))
		public List<ChinaumsDivisionDetailListRowDoc> list;
	}

	@Schema(name = "ChinaumsDivisionDetailListRow", description = "分账流水明细行（12 键）")
	public static class ChinaumsDivisionDetailListRowDoc {

		@Schema(description = "明细 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "分账流水 id（chinaumspay_division 主键）", example = "1")
		public Long division_id;

		@Schema(description = "订单号", example = "1001")
		public Long order_id;

		@Schema(description = "店铺 id", example = "0")
		public Long distributor_id;

		@Schema(description = "订单金额（分；**字符串列原样输出**）", example = "100")
		public String total_fee;

		@Schema(description = "订单实际金额（分；**字符串列原样输出**）", example = "100")
		public String actual_fee;

		@Schema(description = "收单手续费费率（浮点，4 位小数精度）", nullable = true, example = "0.006")
		public Double commission_rate;

		@Schema(description = "收单手续费金额（分）", example = "1")
		public Integer commission_rate_fee;

		@Schema(description = "分账金额（分）", example = "10")
		public Integer division_fee;

		@Schema(description = "订单创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "订单更新时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer update_time;
	}
}