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
 * 仅 OpenAPI 文档；修改销售方成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * InvoiceSellerController.updateSeller:504）。data 恒 13 键行视图
 * （{@code InvoiceSellerRepository.toRowMap}:102-118 / updateEntityAndReturnRow:56-63；类型证据 InvoiceSeller 域 invoice_seller）：
 * 无白名单键或全部等值 → 原样返回当前行（不写库，updated_at 不变）；
 * 有变化 → 仅更新变化列 + updated_at 本次写入 Unix 秒，updateById 后重读返回（重读查无 → 422「未查询到更新数据」）。
 * 副作用（@Transactional）：条件 UPDATE invoice_seller；@ShopLog 非 GET 操作员日志；无异步/第三方。
 * @Activated(routeAlias="update.invoice.seller")。
 */
@Schema(name = "OrdersInvoiceSellerUpdateSuccessEnvelope")
public class OrdersInvoiceSellerUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后销售方行（恒 13 键；无变化时为当前行原样）")
	public OrdersInvoiceSellerUpdateDataDoc data;

	/** 行视图 13 键。证据：InvoiceSellerRepository.toRowMap:102-118；类型见 InvoiceSeller 域。 */
	@Schema(name = "OrdersInvoiceSellerUpdateData")
	public static class OrdersInvoiceSellerUpdateDataDoc {

		@Schema(description = "自增 ID（数字）", example = "1")
		public Long id;

		@Schema(description = "公司 ID（数字；用户可更新列；可 null）", nullable = true, example = "1")
		public Long company_id;

		@Schema(description = "开票人（可 null/空串）", nullable = true, example = "张三")
		public String seller_name;

		@Schema(description = "收款人（可 null/空串）", nullable = true, example = "李四")
		public String payee;

		@Schema(description = "复核人（可 null/空串）", nullable = true, example = "王五")
		public String reviewer;

		@Schema(description = "销售方名称（可 null）", nullable = true, example = "示例科技有限公司")
		public String seller_company_name;

		@Schema(description = "销售方税号（可 null；更新无唯一性校验）", nullable = true, example = "91310000MA1FL0000X")
		public String seller_tax_no;

		@Schema(description = "销售方开户行（可 null）", nullable = true, example = "示例银行上海分行")
		public String seller_bank_name;

		@Schema(description = "销售方银行账号（可 null）", nullable = true, example = "6222000000000000")
		public String seller_bank_account;

		@Schema(description = "销售方电话（可 null）", nullable = true, example = "021-00000000")
		public String seller_phone;

		@Schema(description = "销售方地址（可 null）", nullable = true, example = "上海市示例路 1 号")
		public String seller_address;

		@Schema(description = "创建时间（Unix 秒；用户可更新列；可 null）", nullable = true, example = "1700000000")
		public Integer created_at;

		@Schema(description = "更新时间（Unix 秒；有变化时本次写入，无变化保持原值；可 null）", nullable = true, example = "1700000000")
		public Integer updated_at;
	}
}