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
 * 仅 OpenAPI 文档；删除分类税率成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * CategoryTaxRateController.deleteTaxRate:332-333）。data 恒 1 键 success（布尔，固定 true，
 * CategoryTaxRateAdminDeleteService.deleteTaxRate:76-78）。
 * 服务（:48-79，@Transactional）：getInfoById 查无 → 422「未查询到更新数据」（repository 按 id 全局查找，
 * 现实现未附加 company_id 条件）；tax_rate_type≠ALL 时 category_ids 须非 null 字符串、trim 非空、
 * 可解析为非空数字 JSON 数组（任一不满足 → 422「未查询到更新数据」），并 clearInvoiceTaxFieldsForCategoryIds
 * （分类行查无 → 422「未查询到更新数据」；逐分类 UPDATE items_category SET invoice_tax_rate_id=0/
 * invoice_tax_rate="0"/updated）；ALL 跳过分类清税；deleteById 删除行。
 * @ShopLog 非 GET 操作员日志。@Activated(routeAlias="delete.category.taxrate")。
 */
@Schema(name = "OrdersCategoryTaxRateDeleteSuccessEnvelope")
public class OrdersCategoryTaxRateDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public OrdersCategoryTaxRateDeleteDataDoc data;

	@Schema(name = "OrdersCategoryTaxRateDeleteData")
	public static class OrdersCategoryTaxRateDeleteDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean success;
	}
}