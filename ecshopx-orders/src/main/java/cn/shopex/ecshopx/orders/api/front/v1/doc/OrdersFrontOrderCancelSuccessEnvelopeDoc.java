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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 取消订单成功信封（标准 ApiResult，front WxappOrderController.cancelOrder）。
 * 证据：WxappOrderCancelService.cancelOrder 双路由——
 * ① delivery_status=PENDING → AdminNormalOrderFullCancelService.execute（@Transactional）：
 * data=取消单行（cancelToMap **21 键**：cancel_id 条件〔非 null 才出现〕/order_id/company_id/user_id/distributor_id/total_fee 字符串化、
 * shop_id/supplier_id Long 缺省 0、fee_rate Math.round、progress〔NOTPAY=3 否则 0〕/refund_status〔NOTPAY=SUCCESS 否则 WAIT_CHECK〕等）。
 * 副作用：cancel_orders INSERT/UPDATE、NOTPAY 关单+积分回退+升值积分回退、PAYED 退款 dispatch（afterCommit）、
 * 发票状态 cancel、ERP（聚水潭/旺店通）dispatch、流程日志、SaasErpRefund 事件。
 * ② 其他 delivery_status → AdminNormalOrderPartialCancelService.execute：
 * data=部分取消结果（恒 7 键 aftersales_bn/company_id/order_id/user_id/refund_fee/refund_point/supplier_id Int）。
 * 副作用：售后单创建（auto_aftersales 开启时自动审核仅退款）、行 cancel_item_num 累加、供应商子单收口、
 * 履约 reconcile、待处理通知 dispatch。
 */
@Schema(name = "OrdersFrontOrderCancelSuccessEnvelope")
public class OrdersFrontOrderCancelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**双形态**：整单取消=取消单行（21 键上限）；部分发货取消=售后结果（恒 7 键）",
			oneOf = {
				OrdersFrontOrderCancelFullDataDoc.class,
				OrdersFrontOrderCancelPartialDataDoc.class
			})
	public Object data;

	@Schema(name = "OrdersFrontOrderCancelFullData",
			description = "取消单行（cancelToMap 21 键上限；cancel_id 非 null 才出现；ID/金额字符串化）")
	public static class OrdersFrontOrderCancelFullDataDoc {

		@Schema(description = "取消单号（字符串；**条件**：cancel_id 非 null 才出现）", example = "1")
		public String cancel_id;

		@Schema(description = "订单号（字符串；null → \"\"）", example = "202612070001")
		public String order_id;

		@Schema(description = "公司 ID（字符串；null → \"\"）", example = "38")
		public String company_id;

		@Schema(description = "门店 ID（Long；null → 0）", example = "0")
		public Long shop_id;

		@Schema(description = "会员 ID（字符串；null → \"\"）", example = "101")
		public String user_id;

		@Schema(description = "店铺 ID（字符串；null → \"\"）", example = "9")
		public String distributor_id;

		@Schema(description = "订单类型（DB 原值）", example = "normal")
		public String order_type;

		@Schema(description = "总额（分字符串；null → \"\"）", example = "20500")
		public String total_fee;

		@Schema(description = "进度（Int：NOTPAY 直接取消=3；已支付待审核=0；4=商家拒绝）", example = "0")
		public Integer progress;

		@Schema(description = "取消来源（buyer 本人/chief 团长）", example = "buyer")
		public String cancel_from;

		@Schema(description = "取消原因（other_reason 优先）", example = "不想要了")
		public String cancel_reason;

		@Schema(description = "商家拒绝原因（可 null；重新申请时清空）", example = "null")
		public String shop_reject_reason;

		@Schema(description = "退款状态（NOTPAY=SUCCESS；已支付=WAIT_CHECK）", example = "WAIT_CHECK")
		public String refund_status;

		@Schema(description = "创建时间（Unix 秒 Int）", example = "1765123200")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒 Int）", example = "1765123200")
		public Integer update_time;

		@Schema(description = "币种（缺省 CNY）", example = "CNY")
		public String fee_type;

		@Schema(description = "汇率（Math.round Long；null → 0）", example = "1")
		public Long fee_rate;

		@Schema(description = "货币符号（缺省 ￥）", example = "￥")
		public String fee_symbol;

		@Schema(description = "积分（Int 缺省 0）", example = "0")
		public Integer point;

		@Schema(description = "支付方式（DB 原值，缺省空串）", example = "wxpay")
		public String pay_type;

		@Schema(description = "供应商 ID（Long；null → 0；本端点恒 0）", example = "0")
		public Long supplier_id;
	}

	@Schema(name = "OrdersFrontOrderCancelPartialData",
			description = "部分发货取消结果（恒 7 键；售后单创建，auto_aftersales 开启时自动审核仅退款）")
	public static class OrdersFrontOrderCancelPartialDataDoc {

		@Schema(description = "售后单号（Long）", example = "202612070001")
		public Long aftersales_bn;

		@Schema(description = "公司 ID（Long）", example = "38")
		public Long company_id;

		@Schema(description = "订单号（Long）", example = "202612070001")
		public Long order_id;

		@Schema(description = "会员 ID（Long）", example = "101")
		public Long user_id;

		@Schema(description = "退款金额（分 Int；未发货行合计）", example = "10000")
		public Integer refund_fee;

		@Schema(description = "退款积分（Int）", example = "0")
		public Integer refund_point;

		@Schema(description = "供应商 ID（Int；本端点恒 0）", example = "0")
		public Integer supplier_id;
	}
}