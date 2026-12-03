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
 * 仅 OpenAPI 文档；订单发票列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * InvoiceController.getInvoiceList:112-117）。data 恒 2 键 {list,total_count}
 * （OrderInvoiceListService.executeInvoiceListQuery:98-125）：
 * total_count=selectCount **全局总数**（过滤后全量计数，非当前页行数）；
 * list 元素恒 41 键 = OrderInvoiceApiRowSupport.toColumnNamesData:67-79 的 36 列（COLS_ORDER:26-62，
 * 类型证据 OrderInvoice 域 orders_invoice）+ enrichListRows:217-251 的 5 个新增富化键
 * （invoice_items/regionauth_name/user_mobile/distributor_name/order_holder；user_card_code 为既有列覆写）；
 * invoice_items 行 = OrderInvoiceItemApiRowSupport.toRow:28-50 的 19 键（无详情端点的 item_id/refund 富化）；
 * 空页 {list:[],total_count:0}（无富化）。
 * 过滤（buildFilterWrapper:368-423）：company_id + 13 可选过滤键，ORDER BY id DESC，MyBatis-Plus 分页。
 * 副作用：无（只读 SELECT；GET 不触发 @ShopLog；无异步/第三方）。@Activated(routeAlias="get.invoice.list")。
 */
@Schema(name = "OrdersInvoiceListSuccessEnvelope")
public class OrdersInvoiceListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果（恒 2 键）")
	public OrdersInvoiceListDataDoc data;

	@Schema(name = "OrdersInvoiceListData")
	public static class OrdersInvoiceListDataDoc {

		@Schema(description = "当前页发票行（每行恒 41 键；空页为 []）")
		public List<OrdersInvoiceListRowDoc> list;

		@Schema(description = "全局总数（selectCount 过滤后全量计数，非当前页行数）", example = "1")
		public Long total_count;
	}

	/** 行视图 41 键。证据：COLS_ORDER:26-62 + enrichListRows:217-251（user_card_code 覆写）；类型见 OrderInvoice 域。 */
	@Schema(name = "OrdersInvoiceListRow")
	public static class OrdersInvoiceListRowDoc {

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

		@Schema(description = "订单号（字符串；多订单逗号分隔）", example = "202311010001")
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

		@Schema(description = "开票金额（分）", example = "9900")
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

		@Schema(description = "发票商品行（19 键 toRow 原样，按行 id 升序；无商品 → []）")
		public List<OrdersInvoiceListItemRowDoc> invoice_items;

		@Schema(description = "区域名称（regionauth_id 联查；null/查无 → 空串）", example = "")
		public String regionauth_name;

		@Schema(description = "用户手机号（会员行 mobile；会员查无/null → 空串）", example = "13800000000")
		public String user_mobile;

		@Schema(description = "店铺名称（order_shop_id 联查；空白/0 → 自营；查无 → -）", example = "自营")
		public String distributor_name;

		@Schema(description = "订单归属（首个可解析订单号的 order_holder；查无 → 空串）", example = "self")
		public String order_holder;
	}

	/** 发票商品行 19 键。证据：OrderInvoiceItemApiRowSupport.toRow:28-50；类型见 OrderInvoiceItem 域。 */
	@Schema(name = "OrdersInvoiceListItemRow")
	public static class OrdersInvoiceListItemRowDoc {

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

		@Schema(description = "运营侧订单行 ID（OMS；字符串；可 null）", nullable = true, example = "1")
		public String oid;

		@Schema(description = "商品名称", example = "示例商品")
		public String item_name;

		@Schema(description = "商品编码（可 null）", nullable = true, example = "BN001")
		public String item_bn;

		@Schema(description = "商品主图（存储值；可 null）", nullable = true, example = "https://example.com/item.jpg")
		public String main_img;

		@Schema(description = "商品规格（可 null）", nullable = true)
		public String spec_info;

		@Schema(description = "商品规格描述（存储值；可 null）", nullable = true)
		public String item_spec_desc;

		@Schema(description = "数量", example = "1")
		public Integer num;

		@Schema(description = "金额（分）", example = "9900")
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
	}
}