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

/**
 * 仅 OpenAPI 文档；发票备注更新成功信封（**标准 ApiResult**，{@code ApiResult.ok(...)}，
 * InvoiceController.updateInvoiceRemark:658）。data 两形态：
 * <ul>
 * <li>更新后重读行 → 恒 36 列视图（OrderInvoiceApiRowSupport.toColumnNamesData:67-79，COLS_ORDER:26-62，
 * 类型证据 OrderInvoice 域 orders_invoice）；重读 selectById **不带 company_id 过滤**
 * （OrderInvoiceUpdateService.updateInvoiceRemark:378）；重读查无（极端竞态）→ 36 键全 null 的对象（仍对象形态，
 * toColumnNamesData:69-73）；</li>
 * <li>第二次同条件 selectOne 查无（两次读之间的极端竞态）→ [] 空数组（updateInvoiceRemark:331-333）。</li>
 * </ul>
 * 副作用（updateInvoiceRemark:336-375，无 @Transactional 现实现）：UPDATE orders_invoice SET remark, update_time
 * WHERE id + company_id（0 行 → 422「未查询到更新数据」）+ INSERT orders_invoice_log
 * （**operator_type=system**，user_id=行 user_id 或 1，payload 固定 title/remark=更新发票备注、params=[]、
 * result={field:remark,name:备注,oldValue,newValue}；序列化失败 → 422「记录发票日志失败」）；
 * 不同步订单表、不校验订单/发票状态；@ShopLog 非 GET 操作员日志。@Activated(routeAlias="get.invoice.update.remark")。
 */
@Schema(name = "OrdersInvoiceUpdateRemarkSuccessEnvelope")
public class OrdersInvoiceUpdateRemarkSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "更新结果：更新后重读行（恒 36 列，见 OrdersInvoiceUpdateRemarkRow；重读查无 → 36 键全 null 对象）；"
					+ "两次读之间查无 → [] 空数组（见 OrdersInvoiceUpdateRemarkEmptyArray）",
			oneOf = {
				OrdersInvoiceUpdateRemarkRowDoc.class,
				OrdersInvoiceUpdateRemarkEmptyArrayDoc.class
			})
	public Object data;

	/** 行视图 36 列。证据：OrderInvoiceApiRowSupport.COLS_ORDER:26-62 + toColumnNamesData:67-79；类型见 OrderInvoice 域。 */
	@Schema(name = "OrdersInvoiceUpdateRemarkRow")
	public static class OrdersInvoiceUpdateRemarkRowDoc {

		@Schema(description = "发票自增 ID（数字；重读查无极端竞态时可为 null）", example = "1")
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

		@Schema(description = "手机号码（可 null）", nullable = true, example = "13800000000")
		public String mobile;

		@Schema(description = "开票状态：pending/inProgress/success/waste/failed（本端点不修改）", example = "success")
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

		@Schema(description = "备注（本次写入值；缺失/null 入参 → 空串）", example = "已与买家确认抬头信息")
		public String remark;

		@Schema(description = "是否推送 OMS：0 未推送 / 1 已推送", example = "0")
		public Integer is_oms;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒；本次写入；可 null）", nullable = true, example = "1700000100")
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

		@Schema(description = "用户卡号（可 null）", nullable = true, example = "")
		public String user_card_code;
	}

	@Schema(
			name = "OrdersInvoiceUpdateRemarkEmptyArray",
			description = "更新结果空数组形态：**恒 []**（两次同条件 selectOne 之间查无的极端竞态时 Collections.emptyList()，非对象）")
	public static class OrdersInvoiceUpdateRemarkEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}