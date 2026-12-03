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
 * 仅 OpenAPI 文档；新增分类税率成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * CategoryTaxRateController.createTaxRate:118-119）。data 恒 8 键新建行视图
 * （{@code CategoryTaxRateRepository.insertEntity → toRowMap/rowMapFrom}:51-54,139-150；
 * 类型证据 CategoryTaxRate 域 category_tax_rate）：
 * category_ids 为 JSON 文本（如 "[1,2]"）或 null；invoice_tax_rate 原值（含 %）；created_at/updated_at 本次写入 Unix 秒。
 * 副作用（CategoryTaxRateAdminCreateTxService.createInTransaction:40-69，@Transactional）：
 * INSERT category_tax_rate（id null/≤0 → 422「创建失败」）；category_ids 键存在且 JSON 非 null 非空时
 * 逐分类 UPDATE items_category SET invoice_tax_rate_id/invoice_tax_rate/updated
 * （空集合 → 422「未查询到更新数据」回滚）；@ShopLog 非 GET 操作员日志；无异步/第三方。
 * 本方法无 @Activated。
 */
@Schema(name = "OrdersCategoryTaxRateCreateSuccessEnvelope")
public class OrdersCategoryTaxRateCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建分类税率行（恒 8 键）")
	public OrdersCategoryTaxRateCreateDataDoc data;

	/** 新建行视图 8 键。证据：CategoryTaxRateRepository.rowMapFrom:139-150；类型见 CategoryTaxRate 域。 */
	@Schema(name = "OrdersCategoryTaxRateCreateData")
	public static class OrdersCategoryTaxRateCreateDataDoc {

		@Schema(description = "自增 ID（数字）", example = "1")
		public Long id;

		@Schema(description = "公司 ID（数字，JWT 注入）", example = "1")
		public Long company_id;

		@Schema(description = "销售方 ID（入参原值）", example = "SP001")
		public String sales_party_id;

		@Schema(description = "税率分类：ALL 全部商品 / SPECIFIED 指定分类（入参原值）", example = "SPECIFIED")
		public String tax_rate_type;

		@Schema(description = "分类 ID 数组 JSON 文本（如 \"[1,2]\"；入参值为 null 时存 null）", nullable = true, example = "[1,2]")
		public String category_ids;

		@Schema(description = "发票税率（入参原值，含 %）", example = "13%")
		public String invoice_tax_rate;

		@Schema(description = "创建时间（Unix 秒，本次写入）", example = "1700000000")
		public Integer created_at;

		@Schema(description = "更新时间（Unix 秒，本次写入）", example = "1700000000")
		public Integer updated_at;
	}
}