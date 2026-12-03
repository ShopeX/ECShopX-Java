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
 * 仅 OpenAPI 文档；发票销售方列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * InvoiceSellerController.getSellerList:92-115）。data 恒 2 键 {list,total_count}
 * （InvoiceSellerAdminListService.getSellerList:39-57）：
 * total_count=当前页行数 list.size()（**非全局总数**，现实现无 COUNT 查询）；
 * list 元素恒 13 键行视图（InvoiceSellerRepository.selectSellerListPage:65-84 → toRowMap:102-118；
 * 类型证据 InvoiceSeller 域 invoice_seller）。
 * 分页/过滤：company_id + seller_company_name LIKE %v% + seller_tax_no 精确，
 * ORDER BY id DESC，LIMIT page_size OFFSET (page-1)*page_size。
 * 副作用：无（只读 SELECT；GET 不触发 @ShopLog；无异步/第三方）。@Activated(routeAlias="get.invoice.seller.list")。
 */
@Schema(name = "OrdersInvoiceSellerListSuccessEnvelope")
public class OrdersInvoiceSellerListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果（恒 2 键）")
	public OrdersInvoiceSellerListDataDoc data;

	@Schema(name = "OrdersInvoiceSellerListData")
	public static class OrdersInvoiceSellerListDataDoc {

		@Schema(description = "当前页销售方行（每行恒 13 键；空页为 []）")
		public List<OrdersInvoiceSellerListRowDoc> list;

		@Schema(description = "当前页行数（list.size()，**非全局总数**，现实现无 COUNT 查询）", example = "1")
		public Integer total_count;
	}

	/** 行视图 13 键。证据：InvoiceSellerRepository.toRowMap:102-118；类型见 InvoiceSeller 域。 */
	@Schema(name = "OrdersInvoiceSellerListRow")
	public static class OrdersInvoiceSellerListRowDoc {

		@Schema(description = "自增 ID（数字）", example = "1")
		public Long id;

		@Schema(description = "公司 ID（数字）", example = "1")
		public Long company_id;

		@Schema(description = "开票人（可空串）", example = "张三")
		public String seller_name;

		@Schema(description = "收款人（可空串）", example = "李四")
		public String payee;

		@Schema(description = "复核人（可空串）", example = "王五")
		public String reviewer;

		@Schema(description = "销售方名称", example = "示例科技有限公司")
		public String seller_company_name;

		@Schema(description = "销售方税号（全局唯一）", example = "91310000MA1FL0000X")
		public String seller_tax_no;

		@Schema(description = "销售方开户行", example = "示例银行上海分行")
		public String seller_bank_name;

		@Schema(description = "销售方银行账号", example = "6222000000000000")
		public String seller_bank_account;

		@Schema(description = "销售方电话", example = "021-00000000")
		public String seller_phone;

		@Schema(description = "销售方地址", example = "上海市示例路 1 号")
		public String seller_address;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created_at;

		@Schema(description = "更新时间（Unix 秒；可 null）", nullable = true, example = "1700000000")
		public Integer updated_at;
	}
}