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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；批量库存请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.batchUpdateItemStore}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 经 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）；
 * operator_type 取 JWT，operate_source="supplier"（trim 精确）强制 supplier 分支。
 * {@code ItemsBatchStoreRequestParser.parseAndValidateRows}：items 支持对象数组或 JSON 串（List&lt;Map&gt;）；
 * null/空白串/空数组/解析空 → 未指定商品；非法 JSON/非数组/元素非对象 → items 格式错误；
 * item_id ≥1 整数（BigDecimal/Double/Float 须有限整数值）否则 商品id必填；store 0..999999999 整数否则 库存为0-999999999的整数；
 * is_default trim 后精确 "true" → item_id 按 default_item_id 处理（SPU 全部 SKU）。
 */
@Schema(
		name = "GoodsItemsStoreUpdateBody",
		description = "批量库存请求体（items 必填；JSON 时同名 query 键被 body 覆盖）")
public class GoodsItemsStoreUpdateBodyDoc {

	@Schema(
			description =
					"商品库存行（必填；对象数组或等价的 JSON 串；null/空白串/空数组 → 包装 422「未指定商品」；"
							+ "非法 JSON/非数组/元素非对象 → 包装 422「items 格式错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[{\"item_id\":101,\"store\":100},{\"item_id\":11,\"store\":50,\"is_default\":\"true\"}]")
	public List<GoodsItemsStoreUpdateRowDoc> items;

	@Schema(
			description = "操作来源（可选；trim 后精确 \"supplier\" → 强制供应商分支（覆盖 JWT operator_type）；其余值忽略）",
			example = "supplier")
	public String operate_source;

	@Schema(name = "GoodsItemsStoreUpdateRow", description = "批量库存行（item_id/store 必填）")
	public static class GoodsItemsStoreUpdateRowDoc {

		@Schema(
				description =
						"商品 ID（必填；≥1 整数，数字/数字串，小数须有限整数值；否则 → 包装 422「商品id必填」；"
								+ "is_default=\"true\" 时语义为 default_item_id（SPU），更新其全部 SKU）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "101")
		public Long item_id;

		@Schema(
				description = "库存（必填；0–999999999 整数，数字/数字串，小数须有限整数值；否则 → 包装 422「库存为0-999999999的整数」）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "100")
		public Integer store;

		@Schema(
				description = "按默认商品处理（可选；trim 后精确 \"true\" → item_id 按 default_item_id 更新 SPU 全部 SKU；缺省/其余 → 仅该 item_id）",
				example = "true")
		public String is_default;
	}
}