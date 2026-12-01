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

/**
 * 仅 OpenAPI 文档；批量赠品请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.batchUpdateItemIsgift}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 由 JWT readRequiredLong 注入（缺失/非数字 → 包装 422「company_id 缺失或无效」）；
 * operator_type 取 JWT（supplier 忽略大小写 → 供应商分支）。
 * {@code parseRequiredGoodsIdsForIsGiftUpdate}：item_id 多形态（数字/串 → 单值；Collection/对象数组 → 全部；Map → values）；
 * null/空 → 未指定商品；元素 null/空白/非数字/其他类型 → 商品id无效。
 * **item_id 键语义为 goods_id（产品 SPU ID）**：{@code ItemsIsGiftBatchUpdateService.batchUpdateItemGift} 按
 * listByCompanyIdAndGoodsId/updateIsGiftByCompanyAndGoodsId 以 goods_id 更新。
 * status 必填，trim 后精确 "true"/"false"（区分大小写），否则 → 状态必填,且必须是 true 或 false。
 */
@Schema(
		name = "GoodsItemsIsgiftUpdateBody",
		description = "批量赠品请求体（item_id/status 必填；item_id 语义为 goods_id SPU；JSON 时同名 query 键被 body 覆盖）")
public class GoodsItemsIsgiftUpdateBodyDoc {

	@Schema(
			description =
					"商品 SPU ID（必填；**键名 item_id，语义 goods_id**；多形态：数字/数字串 → 单值；数组 → 批量；对象 → values；"
							+ "null/空 → 包装 422「未指定商品」；元素 null/空白/非数字/其他类型 → 包装 422「商品id无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[11,12]")
	public Object item_id;

	@Schema(
			description = "赠品状态（必填；trim 后精确 \"true\"/\"false\"，区分大小写；否则 → 包装 422「状态必填,且必须是 true 或 false」；"
					+ "true → 未结束促销活动守卫；false → 0 元 SKU 守卫）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"true", "false"},
			example = "true")
	public String status;
}