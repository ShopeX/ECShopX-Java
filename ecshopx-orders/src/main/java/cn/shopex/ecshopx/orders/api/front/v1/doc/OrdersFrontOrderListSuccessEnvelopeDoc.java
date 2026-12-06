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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersListNormalRowDoc;
import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersListSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 订单列表成功信封（标准 ApiResult，front WxappOrderController.getOrderList）。
 * 证据链：WxappOrderListService.getOrderList → WxappOrderListFilterAssembler.built（过滤组装）→
 * WxappOrderListTypeDispatchService（supplier_order/membercard/未注册类型 → 422 无此类型订单！）→
 * WxappFrontNormalOrderListService / WxappFrontServiceOrderListService（共用 AdminOrderListQueryExecutor，
 * 行基底与后台订单列表同源）→ enrichWxappOrderListRows（发票/拆单/优惠/金额富化）→
 * WxappNormalOrderListPhpParityService.applyIfDecoratedNormalList（**PHP 对齐：删 trade 与 9 个键、app_info/dada 空时 []、
 * 补 source_name/create_date/offline_pay_check_status/企业购 6 条件键**）。
 * data 恒 3 键 {list,pager,rate_status}：pager 3 键（count/page_no/page_size，pageSize 默认 50）；
 * rate_status=租户评价开关（Redis）。行=后台 OrdersListNormalRow 基底 + allOf 差量段（新增/覆写键见差量；
 * **被删键**：trade/estimate_get_points/latest_aftersale_time/refund_freight/refund_freight_amount/promotion_discount/
 * auto_cancel_seconds/cny_fee/end_date/app_pay_type_desc——基底 schema 中这些键在 normal 族响应中不出现）。
 * service 族行基底见 OrdersListServiceRow（+source_name/create_date + 发票富化键）。
 * **早退形态**：claims.user_id 宽松 falsy → {list:[],total_count:[]}（见 EarlyEmpty 信封）。
 * 副作用：无（只读 SELECT + Redis 读）。
 */
@Schema(name = "OrdersFrontOrderListSuccessEnvelope")
public class OrdersFrontOrderListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 3 键）")
	public OrdersFrontOrderListDataDoc data;

	@Schema(name = "OrdersFrontOrderListData")
	public static class OrdersFrontOrderListDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = OrdersFrontOrderListRowDoc.class),
				arraySchema = @Schema(description = "订单行（normal 族=后台基底+差量；service 族见 OrdersListServiceRow；create_time DESC）"))
		public List<OrdersFrontOrderListRowDoc> list;

		@Schema(description = "分页信息（恒 3 键；count 总数/page_no/page_size 默认 50）")
		public OrdersListSuccessEnvelopeDoc.OrdersListPagerDoc pager;

		@Schema(description = "租户评价开关（Redis rate_status；非 true → false）", example = "true")
		public Boolean rate_status;
	}

	/**
	 * H5 normal 族订单行：allOf 基底=后台 OrdersListNormalRow（同源 decorate 管线），差量段为本入口新增/覆写键。
	 * 被 PHP 对齐删除的基底键见外层类注释（schema 无法表达删除，以描述为准）。
	 */
	@Schema(
			name = "OrdersFrontOrderListRow",
			allOf = {OrdersListNormalRowDoc.class},
			description = "H5 订单行（基底 OrdersListNormalRow；本段为 wxapp 富化新增/覆写键；trade 等 10 键被删除见描述）")
	public static class OrdersFrontOrderListRowDoc {

		@Schema(
				description = "发票头（首张申请行 36 列 + invoice_items:[]/regionauth_name/user_mobile/user_card_code/distributor_name/"
						+ "order_holder 空串 + invoice_info:{}，共 43 键；**无申请 → [] 空数组**）",
				example = "[]")
		public Object invoice_info;

		@Schema(description = "可开票金额（分）=Σ行(total_fee−refunded_fee>0) + 运费（freight_invoice=2 且 freight_fee>0）", example = "20500")
		public Integer invoice_amount;

		@Schema(description = "是否可开票（checkoutInvoiceStatus≠0）", example = "true")
		public Boolean invoice_able;

		@Schema(description = "发票申请 ID（可开票且有申请头时为其 id，否则 0）", example = "0")
		public Integer invoice_id;

		@Schema(description = "是否拆单展示（is_logistics=true 且 receipt_type=ziti → true，否则 false）", example = "false")
		public Boolean is_split;

		@Schema(description = "行级折算金额（**items 元素内追加**）=total_fee+point_fee+coupon_discount+promotion_discount；同名键亦在订单级覆写为订单级公式", example = "20500")
		public Integer item_fee_new;

		@Schema(description = "行级市值金额（**items 元素内追加**）=(market_price>0?market_price:price)*num", example = "23800")
		public Integer market_fee;

		@Schema(description = "来源名称（source_id 查表；查无 → -）", example = "-")
		public String source_name;

		@Schema(description = "创建时间格式化（yyyy-MM-dd HH:mm:ss；create_time≤0 → 空串）", example = "2026-12-07 10:00:00")
		public String create_date;

		@Schema(description = "线下付款审核状态（offline_payment_status；-1 → null）", example = "0")
		public Integer offline_pay_check_status;

		@Schema(description = "订单购买信息（PHP 对齐 putIfAbsent；缺省 null）", example = "null")
		public Object orders_purchase_info;

		@Schema(description = "企业购模式（条件键：命中企业购活动时；prepaid_point/cash）", example = "cash")
		public String purchase_mode;

		@Schema(description = "企业购模式文案（预充点数/现金/空串）", example = "现金")
		public String purchase_mode_desc;

		@Schema(description = "是否企业购（条件键，命中恒 true）", example = "true")
		public Boolean is_employee_purchase;

		@Schema(description = "企业购标签（条件键，恒 企业购）", example = "企业购")
		public String employee_purchase_tag;

		@Schema(description = "企业购活动 ID（条件键）", example = "5")
		public Long employee_purchase_activity_id;

		@Schema(description = "企业购活动名称（条件键）", example = "双12企业购")
		public String employee_purchase_activity_name;
	}

	/** 早退空形态：claims.user_id 宽松 falsy（null/false/0/空串/\"0\"/空集合）。 */
	@Schema(name = "OrdersFrontOrderListEarlyEmptyEnvelope", description = "订单列表早退信封（user_id falsy，data 恒 {list:[],total_count:[]}）")
	public static class OrdersFrontOrderListEarlyEmptyEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@Schema(description = "早退空数据（恒 2 键，total_count 为**空数组**非数字）")
		public OrdersFrontOrderListEarlyEmptyDataDoc data;
	}

	@Schema(name = "OrdersFrontOrderListEarlyEmptyData")
	public static class OrdersFrontOrderListEarlyEmptyDataDoc {

		@Schema(description = "恒 [] 空数组", example = "[]")
		public List<Object> list;

		@Schema(description = "恒 [] 空数组（非数字）", example = "[]")
		public List<Object> total_count;
	}
}