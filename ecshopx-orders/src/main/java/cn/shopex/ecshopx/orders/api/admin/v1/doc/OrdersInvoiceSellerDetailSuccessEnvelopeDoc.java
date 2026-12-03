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

/**
 * 仅 OpenAPI 文档；发票销售方详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * InvoiceSellerController.getSellerDetail:118-121）。data 恒 13 键行视图
 * （{@code InvoiceSellerRepository.getInfoById → toRowMap}:120-126,102-118；类型证据 InvoiceSeller 域 invoice_seller）。
 * 服务（InvoiceSellerAdminDetailService.getSellerDetail:33-43）：path id trim 后 Long.parseLong，
 * 非数字/空白或行查无 → 422「未找到销售方信息」；repository 按 id 全局查找（现实现未附加 company_id 条件）。
 * 副作用：无（只读 1 次 SELECT；GET 不触发 @ShopLog；无异步/第三方）。本方法无 @Activated。
 */
@Schema(name = "OrdersInvoiceSellerDetailSuccessEnvelope")
public class OrdersInvoiceSellerDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "销售方行（恒 13 键）")
	public OrdersInvoiceSellerDetailDataDoc data;

	/** 行视图 13 键。证据：InvoiceSellerRepository.toRowMap:102-118；类型见 InvoiceSeller 域。 */
	@Schema(name = "OrdersInvoiceSellerDetailData")
	public static class OrdersInvoiceSellerDetailDataDoc {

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