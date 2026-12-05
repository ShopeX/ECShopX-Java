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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 结算选券列表成功信封（标准 ApiResult，front UserDiscountController.newGetCardList）。
 * 证据：{@code UserDiscountNewGetCardListFacadeService.build}——data 恒 3 键 list/total_count/cur。
 * **total_count 字符串**（formatTotalCount）；valid 缺省 true 时剔除不可用行并从 total 减去剔除数（≥0）。
 * cur：formatCur（id/company_id **字符串化**，其余同 toCurResponseMap；无币种行 → {}）。
 * SQL 恒 card_type IN (discount,cash)（page_type=picker 显式同值）+ use_platform（缺省 mall）；
 * valid=true → status IN (1,4) 且在有效期；valid=false/0 → status=2 或未开始或已过期（不可用券列表）。只读。
 */
@Schema(name = "KaquanFrontNewCardListSuccessEnvelope")
public class KaquanFrontNewCardListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（3 键）")
	public KaquanFrontNewCardListDataDoc data;

	@Schema(name = "KaquanFrontNewCardListData")
	public static class KaquanFrontNewCardListDataDoc {

		@ArraySchema(arraySchema = @Schema(description = "选券行列表（end_date ASC, id DESC；valid=true 时仅可用行）"),
				schema = @Schema(implementation = KaquanFrontNewCardRowDoc.class))
		public List<KaquanFrontNewCardRowDoc> list;

		@Schema(description = "总条数（**字符串**；valid=true 时=总数−本页剔除数，≥0）", example = "1")
		public String total_count;

		@Schema(description = "默认币种（id/company_id 字符串化；其余同 KaquanFrontCur；无币种行 → {}）")
		public CurDoc cur;
	}

	@Schema(name = "KaquanFrontNewCardCur", description = "结算选券币种（formatCur；null 值键省略）")
	public static class CurDoc {

		@Schema(description = "币种记录 ID（**字符串**）", example = "1")
		public String id;

		@Schema(description = "公司 ID（**字符串**）", example = "38")
		public String company_id;

		@Schema(description = "币种代码", example = "CNY")
		public String currency;

		@Schema(description = "币种名称", example = "中国人民币")
		public String title;

		@Schema(description = "币种符号", example = "￥")
		public String symbol;

		@Schema(description = "汇率（整数值输出 JSON 整数，否则 Double）", example = "1")
		public Object rate;

		@Schema(description = "是否默认（布尔）", example = "true")
		public Boolean is_default;

		@Schema(description = "适用平台", example = "normal")
		public String use_platform;
	}
}