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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；结算汇总成功信封（**标准 ApiResult**，StatementsController.getSummarized:101）。
 * data 恒 4 键 total_count/list/total_statement_fee_ready/total_statement_fee_done
 * （StatementsAdminGetSummarizedService.getSummarized:159-164）。
 * 过滤（StatementsSummarizedAdminFilterAssembler.assembleListFilter）：company_id + merchant_type（缺省 distributor，可覆盖任意值）
 * + supplier_id/distributor_id/merchant_id/statement_status（ready → IN(ready,confirmed)）+ start_time&gt; / end_time&lt;。
 * **JWT operator_type 越权收敛**：distributor → 强制 distributor_id=JWT（缺省 0）；merchant → 强制 merchant_id=JWT（缺省 0）；
 * supplier → 按 company_id+operator_id 查供应商表得 supplier_id（operator_id 缺失/查无 → 0），**覆盖请求过滤**。
 * 分页 page 缺省 1（&lt;1 归 1）/pageSize 缺省 20（&lt;1 归缺省，无上限）；排序 created DESC。
 * 行恒 28 键：Statements 域 25 键（含 created/updated）+ distributor_name/merchant_name/supplier_name（查无 → 空串）。
 * 两个合计恒 Long（SUM(statement_fee) COALESCE 0）：ready=IN(ready,confirmed)、done=eq done；
 * 合计过滤仅 company_id+merchant_type+operator 强制 ID，**不受**时间/状态/ID 请求过滤影响。
 * 副作用：无（只读 + 名称/供应商 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="statement.summarized.get")。
 */
@Schema(name = "OrdersStatementSummarizedSuccessEnvelope")
public class OrdersStatementSummarizedSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "汇总数据（恒 4 键）")
	public OrdersStatementSummarizedDataDoc data;

	@Schema(name = "OrdersStatementSummarizedData")
	public static class OrdersStatementSummarizedDataDoc {

		@Schema(description = "总条数（int；超 Integer.MAX_VALUE 截断）", example = "1")
		public Integer total_count;

		@Schema(description = "结算单行数组（每行 28 键；无数据 []）")
		public List<OrdersStatementSummarizedRowDoc> list;

		@Schema(description = "待结算合计（分；statement_status IN(ready,confirmed) 的 SUM(statement_fee)，恒数字，无匹配 0；不受时间/状态/ID 请求过滤影响）",
				example = "97500")
		public Long total_statement_fee_ready;

		@Schema(description = "已结算合计（分；statement_status=done 的 SUM(statement_fee)，恒数字，无匹配 0；不受时间/状态/ID 请求过滤影响）",
				example = "0")
		public Long total_statement_fee_done;
	}

	/** 结算汇总行：Statements 域 25 键 + 3 名称键。证据：statementToRow:197-224 + getSummarized:143-155。 */
	@Schema(name = "OrdersStatementSummarizedRow", description = "结算汇总行（恒 28 键）")
	public static class OrdersStatementSummarizedRowDoc {

		@Schema(description = "结算单 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "商户 ID", example = "0")
		public Long merchant_id;

		@Schema(description = "供应商 ID（缺省 0）", example = "0")
		public Long supplier_id;

		@Schema(description = "店铺 ID", example = "1")
		public Long distributor_id;

		@Schema(description = "结算主体类型（缺省 distributor；supplier 行为 supplier）", example = "distributor")
		public String merchant_type;

		@Schema(description = "结算单号", example = "S202311010001")
		public String statement_no;

		@Schema(description = "订单数", example = "10")
		public Integer order_num;

		@Schema(description = "订单总额（分）", example = "99000")
		public Integer total_fee;

		@Schema(description = "运费（分）", example = "1000")
		public Integer freight_fee;

		@Schema(description = "同城配送运费（分）", example = "0")
		public Integer intra_city_freight_fee;

		@Schema(description = "分销佣金（分）", example = "500")
		public Integer rebate_fee;

		@Schema(description = "退款金额（分）", example = "0")
		public Integer refund_fee;

		@Schema(description = "应结金额（分）", example = "97500")
		public Integer statement_fee;

		@Schema(description = "结算周期起（Unix 秒）", example = "1698768000")
		public Integer start_time;

		@Schema(description = "结算周期止（Unix 秒）", example = "1701360000")
		public Integer end_time;

		@Schema(description = "商家确认时间（Unix 秒；未确认 null）", example = "1700000000")
		public Integer confirm_time;

		@Schema(description = "平台结算时间（Unix 秒；未结算 null）", example = "null")
		public Integer statement_time;

		@Schema(description = "结算状态：ready 待确认 / confirmed 已确认待结算 / done 已结算", example = "confirmed")
		public String statement_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "积分抵扣金额（分；缺省 0）", example = "0")
		public Integer point_fee;

		@Schema(description = "退款单数（缺省 0）", example = "0")
		public Integer refund_num;

		@Schema(description = "退还积分（缺省 0）", example = "0")
		public Integer refund_point;

		@Schema(description = "退还成本（分；缺省 0）", example = "0")
		public Integer refund_cost_fee;

		@Schema(description = "店铺名称（按 company_id+id 查，查无 → 空串）", example = "示例店铺")
		public String distributor_name;

		@Schema(description = "商户名称（按 company_id+id 查，查无 → 空串）", example = "")
		public String merchant_name;

		@Schema(description = "供应商名称（按 id 查，无公司过滤；查无 → 空串）", example = "")
		public String supplier_name;
	}
}