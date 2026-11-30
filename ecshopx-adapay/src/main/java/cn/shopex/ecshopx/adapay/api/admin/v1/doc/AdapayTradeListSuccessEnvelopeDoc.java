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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （data 固定 list/total/total_count；total 为全量聚合，camelCase 键）。
 */
@Schema(name = "AdapayTradeListSuccessEnvelope")
public class AdapayTradeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果")
	public AdapayTradeListDataDoc data;

	@Schema(name = "AdapayTradeListData")
	public static class AdapayTradeListDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = AdapayTradeListRowDoc.class),
				arraySchema =
						@Schema(description = "交易单数组（当前页，time_start 降序；pageSize≤0 全量）；无匹配为 []"))
		public List<AdapayTradeListRowDoc> list;

		@Schema(description = "全量聚合（分）：totalFee=Σ实付；payFee=Σ(实付-已退)；divFee=Σ分账；adapayFee=Σ手续费")
		public AdapayTradeListTotalDoc total;

		@Schema(description = "匹配总数（分组后行数）", example = "1")
		public Integer total_count;
	}

	@Schema(name = "AdapayTradeListTotal")
	public static class AdapayTradeListTotalDoc {

		@Schema(description = "实付合计（分）", example = "100")
		public Long totalFee;

		@Schema(description = "净实付合计（实付-已退，分）", example = "100")
		public Long payFee;

		@Schema(description = "分账合计（分）", example = "0")
		public Long divFee;

		@Schema(description = "手续费合计（分）", example = "0")
		public Long adapayFee;
	}
}