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
 * （data 8 固定键：cash_balance/cash_limit/commission_fee/cash_types/search_options/
 * auto_draw_cash/count/list）。
 */
@Schema(name = "AdapayDrawcashGetListSuccessEnvelope")
public class AdapayDrawcashGetListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "提现页数据")
	public AdapayDrawcashGetListDataDoc data;

	@Schema(name = "AdapayDrawcashGetListData")
	public static class AdapayDrawcashGetListDataDoc {

		@Schema(
				description = "可提现余额（分）= 汇付可用余额（分）- cash_limit；余额出站查询失败时整个接口报错",
				example = "900")
		public Long cash_balance;

		@Schema(
				description = "本次提现限额（分）= min(提现下限配置, 可用余额)；非主商户可被按会员覆盖配置替换",
				example = "100")
		public Long cash_limit;

		@Schema(description = "手续费，固定 0", example = "0")
		public Integer commission_fee;

		@ArraySchema(
				arraySchema = @Schema(description = "取现类型枚举，固定 [\"D0\",\"D1\",\"T1\"]"),
				schema = @Schema(type = "string", example = "D0"))
		public List<String> cash_types;

		@Schema(
				description =
						"状态筛选下拉，固定 {status:[{label:提现成功,value:succeeded},{label:提现失败,value:failed},"
								+ "{label:提现中,value:pending}]}",
				example =
						"{\"status\":[{\"label\":\"提现成功\",\"value\":\"succeeded\"},{\"label\":\"提现失败\","
								+ "\"value\":\"failed\"},{\"label\":\"提现中\",\"value\":\"pending\"}]}")
		public Object search_options;

		@Schema(
				description = "自动提现开关（租户配置 auto_draw_cash；缺失/空白归 \"N\"）",
				example = "N")
		public String auto_draw_cash;

		@Schema(description = "匹配总数", example = "1")
		public Integer count;

		@ArraySchema(
				schema = @Schema(implementation = AdapayDrawcashListRowDoc.class),
				arraySchema = @Schema(description = "提现记录数组（当前页，create_time 降序）；无匹配为 []"))
		public List<AdapayDrawcashListRowDoc> list;
	}
}