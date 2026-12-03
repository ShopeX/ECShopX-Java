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
 * 仅 OpenAPI 文档；结算明细成功信封（**标准 ApiResult**，StatementsController.getDetail）。
 * data 恒 2 键 total_count/list（StatementsAdminGetDetailService.getDetail:67-202）。
 * 过滤：statement_id **原串字符串匹配**（无数值校验，非数字 → 空结果不报错）+ company_id；
 * start_time/end_time 真值且可 parseLong → created >/&lt;（超 int 夹边界；非数字忽略）；order_id 真值 → CAST LIKE 模糊（转义）；
 * 角色维度：distributor/merchant/supplier 会话分别加 distributor_id/merchant_id/supplier_id（同确认结算）；admin/staff 全租户。
 * 分页 page 缺省 1（<1 归 1）/pageSize 缺省 20（<1 归缺省，**无上限**）；无显式排序。
 * 行 = statementDetailsToRow 25 键 + distributor_name/merchant_name/supplier_name（查无 → 空串）+
 * **end_time 双形态**（订单 end_time>0 → \"yyyy-MM-dd HH:mm:ss\" Asia/Shanghai 字符串；否则 **int 0**）。
 * 副作用：无（只读 + 名称/订单 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="statement.detail.get")。
 */
@Schema(name = "OrdersStatementDetailSuccessEnvelope")
public class OrdersStatementDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersStatementDetailDataDoc data;

	@Schema(name = "OrdersStatementDetailData")
	public static class OrdersStatementDetailDataDoc {

		@Schema(description = "总条数（int；超 Integer.MAX_VALUE 截断）", example = "10")
		public Integer total_count;

		@Schema(description = "结算明细行数组（每行 29 键；无数据 []）")
		public List<OrdersStatementDetailRowDoc> list;
	}

	/** 明细行。证据：statementDetailsToRow:277-305（25 键）+ getDetail:175-193 追加 4 键；类型见 StatementDetails 域。 */
	@Schema(name = "OrdersStatementDetailRow")
	public static class OrdersStatementDetailRowDoc {

		@Schema(description = "明细 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "商户 ID", example = "0")
		public Long merchant_id;

		@Schema(description = "供应商 ID（缺省 0）", example = "0")
		public Long supplier_id;

		@Schema(description = "店铺 ID", example = "1")
		public Long distributor_id;

		@Schema(description = "结算单 ID", example = "1")
		public Long statement_id;

		@Schema(description = "结算单号", example = "S202311010001")
		public String statement_no;

		@Schema(description = "订单号", example = "202311010001")
		public Long order_id;

		@Schema(description = "订单总额（分）", example = "9900")
		public Integer total_fee;

		@Schema(description = "运费（分）", example = "100")
		public Integer freight_fee;

		@Schema(description = "同城配送运费（分）", example = "0")
		public Integer intra_city_freight_fee;

		@Schema(description = "分销佣金（分）", example = "50")
		public Integer rebate_fee;

		@Schema(description = "退款金额（分）", example = "0")
		public Integer refund_fee;

		@Schema(description = "应结金额（分）", example = "9750")
		public Integer statement_fee;

		@Schema(description = "支付方式", example = "wxpayjs")
		public String pay_type;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "商品数量（缺省 0）", example = "2")
		public Integer num;

		@Schema(description = "商品金额（分；缺省 0）", example = "9800")
		public Integer item_fee;

		@Schema(description = "平台佣金（分；缺省 0）", example = "0")
		public Integer commission_fee;

		@Schema(description = "成本（分；缺省 0）", example = "0")
		public Integer cost_fee;

		@Schema(description = "积分抵扣金额（分；缺省 0）", example = "0")
		public Integer point_fee;

		@Schema(description = "退款单数（缺省 0）", example = "0")
		public Integer refund_num;

		@Schema(description = "退还积分（缺省 0）", example = "0")
		public Integer refund_point;

		@Schema(description = "退还成本（分；缺省 0）", example = "0")
		public Integer refund_cost_fee;

		@Schema(description = "店铺名称（明细/订单 distributor_id 兜底查名；查无 → 空串）", example = "示例店铺")
		public String distributor_name;

		@Schema(description = "商户名称（查无 → 空串）", example = "")
		public String merchant_name;

		@Schema(description = "供应商名称（查无 → 空串）", example = "")
		public String supplier_name;

		@Schema(description = "订单完成时间（**双形态**：订单 end_time>0 → \"yyyy-MM-dd HH:mm:ss\" Asia/Shanghai 字符串；否则 **int 0**）", example = "2023-11-01 12:00:00")
		public Object end_time;
	}
}