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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；批量商品基础行（WxappGoodsItemsBatchService.toBatchRow，5 固定键：item_id/item_name/itemName/price/pics）。
 * 多语言覆盖 item_name 后 itemName 同步。轻量查询不校验 approve_status/audit_status。
 */
@Schema(name = "GoodsFrontBatchItemRow", description = "批量商品基础行（5 固定键）")
public class GoodsFrontBatchItemRowDoc {

	@Schema(description = "商品 SKU id", example = "101")
	public Long item_id;

	@Schema(description = "商品名（多语言覆盖；可 null）", example = "口罩", nullable = true)
	public String item_name;

	@Schema(description = "商品名驼峰镜像（多语言覆盖后同步）", example = "口罩")
	public String itemName;

	@Schema(description = "销售价（分；null → 0）", example = "10000")
	public Integer price;

	@Schema(description = "商品图（resolvePicsForListRow：JSON 数组解码/单串；可 null）", nullable = true)
	public Object pics;

	@Schema(description = "商品 URL 别名（条件输出：仅非空时下发，未设置不下发该键）", example = "openmove")
	public String url_key;
}
