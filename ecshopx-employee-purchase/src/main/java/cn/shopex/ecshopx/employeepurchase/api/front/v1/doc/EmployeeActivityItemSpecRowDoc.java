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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import cn.shopex.ecshopx.goods.api.admin.v1.doc.GoodsItemsDetailRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；内购活动商品详情 spec_items 元素（allOf 基础 goods SKU 行 GoodsItemsDetailSpecRow + 活动覆盖键）。
 * 证据：EmployeePurchaseActivityItemDetailService.overlayActivityItemSaleFields/putActivityItemLimitFields；
 * 在架判定 shelf_status null 或 1（ActivityItems）；goods 基础键见 GoodsItemsDetailSpecRow（含 custom_spec_id/name）。
 */
@Schema(name = "EmployeeActivityItemSpecRow", allOf = {GoodsItemsDetailRowDoc.GoodsItemsDetailSpecRowDoc.class})
public class EmployeeActivityItemSpecRowDoc {

	@Schema(description = "活动价（分；**覆盖**：在架 activity_items.activity_price；下架/无活动行不输出）", example = "9000", nullable = true)
	public Integer activity_price;

	@Schema(description = "库存（**覆盖**：不共享库存且在架 → activity_store（null → 0）；下架/无活动行 → 0；共享库存且在架保留 goods 原值；多规格分支主行 store 为各 SKU 之和）", example = "50")
	public Integer store;

	@Schema(description = "商品状态（**覆盖**：下架/无活动行 → instock；在架保留 goods 原值）", example = "onsale")
	public String approve_status;

	@Schema(description = "每人限购数量（**恒输出**：activity_items.limit_num；null/下架/无活动行 → 0）", example = "2")
	public Integer limit_num;

	@Schema(description = "每人限额（分；**恒输出**：activity_items.limit_fee；null/下架/无活动行 → 0）", example = "50000")
	public Integer limit_fee;
}
