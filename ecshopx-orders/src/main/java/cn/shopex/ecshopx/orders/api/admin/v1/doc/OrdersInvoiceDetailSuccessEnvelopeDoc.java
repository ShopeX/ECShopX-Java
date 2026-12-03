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
import java.util.ArrayList;
import java.util.List;

/**
 * 仅 OpenAPI 文档；订单发票详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * InvoiceController.getInvoiceDetail:124-128）。data 恒 41 键
 * （OrderInvoiceDetailService.getInvoiceDetail:87-211）：
 * OrderInvoiceApiRowSupport.toColumnNamesData:67-79 的 36 列（COLS_ORDER:26-62，类型证据 OrderInvoice 域 orders_invoice；
 * user_card_code 被会员行覆写:113）+ user_mobile:112 + refundDetail:182-187 + refund_fee:189-198 + invoices:200-201 + invoice_items:202。
 * invoice_items 行 = OrderInvoiceItemApiRowSupport.toRow:28-50 的 19 键（OrderInvoiceItem 域 orders_invoice_item）
 * + item_id/main_img/item_spec_desc 订单行富化:167-180（运费行 item_bn=shippingFeeLine/shippingFeeLine888 主图换运费图）
 * + refund_fee/refund_num:189-198 = 22 键；invoice_status=pending 时 applyPendingRefundRecalc:217-266
 * 重算行 amount/num（original-退款）并覆写顶层 invoice_amount/refund_fee。
 * invoices = buildInvoicesList:268-349 蓝票（query_content）/红票（red_content）各至多 1 条 4 键。
 * refundDetail：order_id 空白/"0" → []；否则 {itemRefundFee,itemRefundFee 空 → []；itemsAftersales 同}
 * （buildRefundDetailForInvoice:410-478，动态键为 item_id 字符串；异常 → 双空形态）。
 * 副作用：无（只读 SELECT；GET 不触发 @ShopLog；无异步/第三方）。本方法无 @Activated。
 */
@Schema(name = "OrdersInvoiceDetailSuccessEnvelope")
public class OrdersInvoiceDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发票详情（恒 41 键）")
	public OrdersInvoiceDetailDataDoc data;

	/** 详情 41 键。证据：getInvoiceDetail:87-211 + COLS_ORDER:26-62；类型见 OrderInvoice 域。 */
	@Schema(name = "OrdersInvoiceDetailData")
	public static class OrdersInvoiceDetailDataDoc {

		@Schema(description = "发票自增 ID（数字）", example = "1")
		public Long id;

		@Schema(description = "发票申请单号", example = "202311010001")
		public String invoice_apply_bn;

		@Schema(description = "用户 ID（数字）", example = "1")
		public Long user_id;

		@Schema(description = "公司 ID（数字）", example = "1")
		public Long company_id;

		@Schema(description = "区域 ID（数字；可 null）", nullable = true, example = "0")
		public Long regionauth_id;

		@Schema(description = "订单号（字符串；多订单逗号分隔；本端点要求单一数字订单号）", example = "202311010001")
		public String order_id;

		@Schema(description = "开票类型：enterprise 企业 / individual 个人", example = "enterprise")
		public String invoice_type;

		@Schema(description = "公司抬头", example = "示例科技有限公司")
		public String company_title;

		@Schema(description = "公司税号（可 null）", nullable = true, example = "91310000MA1FL0000X")
		public String company_tax_number;

		@Schema(description = "公司地址（可 null）", nullable = true, example = "上海市示例路 1 号")
		public String company_address;

		@Schema(description = "公司电话（可 null）", nullable = true, example = "021-00000000")
		public String company_telephone;

		@Schema(description = "开户银行（可 null）", nullable = true, example = "示例银行上海分行")
		public String bank_name;

		@Schema(description = "开户账号（可 null）", nullable = true, example = "6222000000000000")
		public String bank_account;

		@Schema(description = "电子邮箱（可 null）", nullable = true, example = "user@example.com")
		public String email;

		@Schema(description = "手机号码（发票行存储值；可 null）", nullable = true, example = "13800000000")
		public String mobile;

		@Schema(description = "开票状态：pending 待开票 / inProgress 开票中 / success 开票成功 / waste 已作废 / failed 开票失败", example = "pending")
		public String invoice_status;

		@Schema(description = "重试次数", example = "0")
		public Integer try_times;

		@Schema(description = "开票金额（分；pending 时按退款重算覆写为行 amount 合计）", example = "9900")
		public Integer invoice_amount;

		@Schema(description = "发票文件地址（可 null）", nullable = true)
		public String invoice_file_url;

		@Schema(description = "红票文件地址（可 null）", nullable = true)
		public String invoice_file_url_red;

		@Schema(description = "开票方式：online 线上 / offline 线下", example = "online")
		public String invoice_method;

		@Schema(description = "开票来源：user 客户端 / oms", example = "user")
		public String invoice_source;

		@Schema(description = "备注（可 null）", nullable = true)
		public String remark;

		@Schema(description = "是否推送 OMS：0 未推送 / 1 已推送", example = "0")
		public Integer is_oms;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒；可 null）", nullable = true, example = "1700000000")
		public Integer update_time;

		@Schema(description = "开票类型编码：01 增值税专用发票 / 02 增值税普通发票", example = "02")
		public String invoice_type_code;

		@Schema(description = "订单完成时间（Unix 秒；可 null）", nullable = true)
		public Integer end_time;

		@Schema(description = "售后截止时间（Unix 秒；可 null）", nullable = true)
		public Integer close_aftersales_time;

		@Schema(description = "蓝票查询内容（JSON 文本原样透传；未设置/空白 → null）", nullable = true)
		public String query_content;

		@Schema(description = "冲红内容（JSON 文本原样透传；未设置/空白 → null）", nullable = true)
		public String red_content;

		@Schema(description = "发票流水号（可 null）", nullable = true)
		public String serial_no;

		@Schema(description = "红冲流水号（可 null）", nullable = true)
		public String red_serial_no;

		@Schema(description = "红冲申请单号（可 null）", nullable = true)
		public String red_apply_bn;

		@Schema(description = "订单店铺 ID（字符串；可 null）", nullable = true, example = "0")
		public String order_shop_id;

		@Schema(description = "用户卡号（**会员行覆写**；会员查无/null → 空串）", example = "")
		public String user_card_code;

		@Schema(description = "用户手机号（会员行 mobile；会员查无/null → 空串）", example = "13800000000")
		public String user_mobile;

		@Schema(
				description = "退款明细：order_id 空白/\"0\" → [] 空数组（见 OrdersInvoiceDetailRefundDetailEmptyArray）；"
						+ "否则对象（见 OrdersInvoiceDetailRefundDetail，itemRefundFee/itemsAftersales 各自空时亦为 []）",
				oneOf = {
					OrdersInvoiceDetailRefundDetailDoc.class,
					OrdersInvoiceDetailRefundDetailEmptyArrayDoc.class
				})
		public Object refundDetail;

		@Schema(description = "退款总额（分；非 pending 恒 0；pending 为行 refund_fee 合计）", example = "0")
		public Integer refund_fee;

		@Schema(description = "蓝票/红票票据列表（query_content/red_content 各至多 1 条；无内容时 []）")
		public List<OrdersInvoiceDetailTicketDoc> invoices;

		@Schema(description = "发票商品行（每行恒 22 键；按行 id 升序）")
		public List<OrdersInvoiceDetailItemRowDoc> invoice_items;
	}

	/** 退款明细对象。证据：buildRefundDetailForInvoice:466-473；动态键为 item_id 字符串。 */
	@Schema(name = "OrdersInvoiceDetailRefundDetail")
	public static class OrdersInvoiceDetailRefundDetailDoc {

		@Schema(
				description = "按商品聚合的已退款（仅 aftersales_status=2 完成售后累加）：Map，键为 item_id 字符串，"
						+ "值 3 键 refund_fee/refund_point/num（分/积分/件）；无聚合 → [] 空数组。"
						+ "样例：{\"1\":{\"refund_fee\":10,\"refund_point\":0,\"num\":1}}",
				example = "{\"1\":{\"refund_fee\":10,\"refund_point\":0,\"num\":1}}")
		public Object itemRefundFee;

		@Schema(
				description = "按商品的售后单信息：Map，键为 item_id 字符串，值 3 键 aftersales_bn（字符串）/aftersales_status（int）/"
						+ "create_time（Unix 秒）；同商品多售后取最后一条；无售后 → [] 空数组。"
						+ "样例：{\"1\":{\"aftersales_bn\":\"202311141234567\",\"aftersales_status\":2,\"create_time\":1700000000}}",
				example = "{\"1\":{\"aftersales_bn\":\"202311141234567\",\"aftersales_status\":2,\"create_time\":1700000000}}")
		public Object itemsAftersales;
	}

	@Schema(
			name = "OrdersInvoiceDetailRefundDetailEmptyArray",
			description = "退款明细空数组形态：**恒 []**（order_id 空白/\"0\" 时 List.of()，非对象）")
	public static class OrdersInvoiceDetailRefundDetailEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}

	/** 票据 4 键。证据：mapBlueInvoice:312-328 / mapRedInvoice:330-349。 */
	@Schema(name = "OrdersInvoiceDetailTicket")
	public static class OrdersInvoiceDetailTicketDoc {

		@Schema(description = "票据方向：blue 蓝票（query_content）/ red 红票（red_content）", example = "blue")
		public String invoice_type;

		@Schema(description = "发票号码（invoiceNo/invoice_no 标量：数字或可解析 Long 的字符串 → 数字，否则原字符串；蓝票缺失 → \"\"，红票缺失 → 0）", example = "24312000000012345678")
		public Object invoice_no;

		@Schema(description = "发票代码（invoiceCode/invoice_code 优先，缺省 serialNo/serial_no；蓝票字符串〔缺失 \"\"〕，红票标量〔缺失 0〕）", example = "031002100111")
		public Object invoice_code;

		@Schema(description = "开票时间（Unix 秒；invoiceTime/invoice_time 数字或日期表达式解析；缺失/解析失败 → 0）", example = "1700000000")
		public Integer create_time;
	}

	/** 发票商品行 22 键。证据：OrderInvoiceItemApiRowSupport.toRow:28-50 + 富化:167-180 + refund_fee/refund_num:189-198。 */
	@Schema(name = "OrdersInvoiceDetailItemRow")
	public static class OrdersInvoiceDetailItemRowDoc {

		@Schema(description = "发票商品行自增 ID（数字）", example = "1")
		public Long id;

		@Schema(description = "用户 ID（数字）", example = "1")
		public Long user_id;

		@Schema(description = "公司 ID（数字）", example = "1")
		public Long company_id;

		@Schema(description = "关联发票 ID（数字）", example = "1")
		public Long invoice_id;

		@Schema(description = "发票申请单号", example = "202311010001")
		public String invoice_apply_bn;

		@Schema(description = "订单号（字符串）", example = "202311010001")
		public String order_id;

		@Schema(description = "运营侧订单行 ID（OMS；字符串；可 null；用于关联订单行富化）", nullable = true, example = "1")
		public String oid;

		@Schema(description = "商品名称", example = "示例商品")
		public String item_name;

		@Schema(description = "商品编码（可 null；shippingFeeLine/shippingFeeLine888 为运费行）", nullable = true, example = "BN001")
		public String item_bn;

		@Schema(description = "商品主图（**订单行 pic 覆写**；订单行查无 → 空串；运费行 → 运费图〔SHIIP_INVOICE_MAIN_IMG 环境配置或缺省 CDN 图〕）", example = "https://example.com/item.jpg")
		public String main_img;

		@Schema(description = "商品规格（可 null）", nullable = true)
		public String spec_info;

		@Schema(description = "商品规格描述（**订单行 item_spec_desc 覆写**；订单行查无 → 空串）", example = "")
		public String item_spec_desc;

		@Schema(description = "数量（pending 时重算为 original_num-refund_num）", example = "1")
		public Integer num;

		@Schema(description = "金额（分；pending 时重算为 original_amount-refund_fee）", example = "9900")
		public Integer amount;

		@Schema(description = "发票税率（如 13%；可 null）", nullable = true, example = "13%")
		public String invoice_tax_rate;

		@Schema(description = "原始数量（可 null）", nullable = true, example = "1")
		public Integer original_num;

		@Schema(description = "原始金额（分；可 null）", nullable = true, example = "9900")
		public Integer original_amount;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒；可 null）", nullable = true, example = "1700000000")
		public Integer update_time;

		@Schema(description = "商品 ID（**订单行 item_id 富化**；订单行查无 → 0）", example = "1")
		public Integer item_id;

		@Schema(description = "行退款金额（分；非 pending 恒 0；pending 取 itemRefundFee 聚合，无 → 0）", example = "0")
		public Integer refund_fee;

		@Schema(description = "行退款数量（非 pending 恒 0；pending 取 itemRefundFee 聚合，无 → 0）", example = "0")
		public Integer refund_num;
	}
}