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
 * 仅 OpenAPI 文档；修改分类税率成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * CategoryTaxRateController.updateTaxRate:542-543）。data 恒 8 键更新后重读行视图
 * （{@code CategoryTaxRateRepository.updateByIdPartialReturningRow}:74-116 → toRowMap/rowMapFrom:139-150；
 * 类型证据 CategoryTaxRate 域 category_tax_rate）：
 * 仅更新请求中出现的键（company_id 恒由 JWT 覆写）；updated_at 本次写入 Unix 秒；
 * category_ids 数组分支存 JSON 文本，非数组形态原样存储；行查无/重读查无 → 422「未查询到更新数据」。
 * 副作用：category_ids 数组分支先 UPDATE items_category 清本税率旧绑定（invoice_tax_rate_id=0/invoice_tax_rate="0"）
 * 再逐分类回写新绑定；UPDATE category_tax_rate 部分列；服务方法无 @Transactional（现实现）；
 * @ShopLog 非 GET 操作员日志；无异步/第三方。@Activated(routeAlias="update.category.taxrate")。
 */
@Schema(name = "OrdersCategoryTaxRateUpdateSuccessEnvelope")
public class OrdersCategoryTaxRateUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后分类税率行（恒 8 键）")
	public OrdersCategoryTaxRateUpdateDataDoc data;

	/** 行视图 8 键。证据：CategoryTaxRateRepository.rowMapFrom:139-150；类型见 CategoryTaxRate 域。 */
	@Schema(name = "OrdersCategoryTaxRateUpdateData")
	public static class OrdersCategoryTaxRateUpdateDataDoc {

		@Schema(description = "自增 ID（数字）", example = "1")
		public Long id;

		@Schema(description = "公司 ID（数字，JWT 覆写）", example = "1")
		public Long company_id;

		@Schema(description = "销售方 ID", example = "1")
		public String sales_party_id;

		@Schema(description = "税率分类：ALL 全部商品 / SPECIFIED 指定分类", example = "SPECIFIED")
		public String tax_rate_type;

		@Schema(description = "分类 ID 数组 JSON 文本（如 \"[1,2]\"；非数组形态原样存储；可 null）", nullable = true, example = "[1,2]")
		public String category_ids;

		@Schema(description = "发票税率（原值，含 %）", example = "13%")
		public String invoice_tax_rate;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created_at;

		@Schema(description = "更新时间（Unix 秒，本次写入）", example = "1700000000")
		public Integer updated_at;
	}
}