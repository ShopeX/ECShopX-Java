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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；组合商品子品行（恒 15 键）。
 * 证据：WxappH5PackageCartSupport.enrichPackageCartLine:182-201 — parent_id=主行 cart_id 字符串（null → ""）；
 * price=活动 new_price 子品价（本端点 userDevice=null≠pc 恒写入）；discount_fee=0；num=主行 num；
 * total_fee=Long 子品价*num；store/market_price/brief/item_type/approve_status/item_name/item_spec_desc=子品 SKU 原值；
 * item_id=子品 ID 字符串；pics=子品 SKU 首图 URL 字符串；is_last_price=true。
 */
@Schema(name = "OrdersFrontCartPackageChild", description = "组合商品子品行（恒 15 键）")
public class OrdersFrontCartPackageChildDoc {

	@Schema(description = "主行 cart_id 字符串（null → \"\"）", example = "9001")
	public Object parent_id;

	@Schema(description = "子品活动价（分；new_price 配置）", example = "1000")
	public Integer price;

	@Schema(description = "恒 0", example = "0")
	public Integer discount_fee;

	@Schema(description = "数量（=主行 num）", example = "2")
	public Object num;

	@Schema(description = "子品应付（分 Long = price*num）", example = "2000")
	public Long total_fee;

	@Schema(description = "子品 SKU 库存（原值，可 null）", example = "50")
	public Object store;

	@Schema(description = "子品 SKU 市场价（原值，可 null）", example = "1500")
	public Object market_price;

	@Schema(description = "子品 SKU 简介（原值，可 null）", example = "null")
	public Object brief;

	@Schema(description = "子品 SKU 商品类型（原值，可 null）", example = "normal")
	public Object item_type;

	@Schema(description = "子品 SKU 上架状态（原值，可 null）", example = "onsale")
	public Object approve_status;

	@Schema(description = "子品 SKU 商品名（原值，可 null）", example = "子商品A")
	public Object item_name;

	@Schema(description = "子品 SKU ID（字符串）", example = "1002")
	public String item_id;

	@Schema(description = "子品首图 URL 字符串（无图 \"\"）", example = "https://cdn.example.com/b.jpg")
	public String pics;

	@Schema(description = "子品规格描述（原值，可 null）", example = "null")
	public Object item_spec_desc;

	@Schema(description = "恒 true", example = "true")
	public Boolean is_last_price;
}