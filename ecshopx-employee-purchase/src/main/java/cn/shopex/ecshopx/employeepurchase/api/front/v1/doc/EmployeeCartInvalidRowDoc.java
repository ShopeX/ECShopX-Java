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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；内购购物车失效行（cartEntityToMap 基础 10 键〔非空才输出〕+ shop_id=0/shop_type=employee_purchase 覆写 + DataList 阶段 price/sale_price/item_name/pics 覆写；handle 可能再覆写 num/sale_price）。
 * 失效判定：SKU 不存在 / shop_id 非 0 且不在有效店铺集 / approve_status 非 onsale·offline_sale / drug 与 special_type 不匹配 / is_gift 真 / 数量 0 且库存≤0。
 * 与有效行不同：**不做 PHP 字符串化**（保留 DB Long/Boolean）；失效行 cart_id 会被批量 UPDATE is_checked=false。
 */
@Schema(name = "EmployeeCartInvalidRow", description = "失效购物车行（14 键；未 PHP 字符串化）")
public class EmployeeCartInvalidRowDoc {

	@Schema(description = "购物车行 id（DB 原样 Long，非空才输出）", example = "1002")
	public Long cart_id;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "企业 id", example = "2")
	public Long enterprise_id;

	@Schema(description = "活动 id", example = "5")
	public Long activity_id;

	@Schema(description = "用户 id（DB 原样）", example = "101")
	public Long user_id;

	@Schema(description = "店铺类型（恒 employee_purchase 覆写）", example = "employee_purchase")
	public String shop_type;

	@Schema(description = "店铺 id（恒 0 覆写）", example = "0")
	public Long shop_id;

	@Schema(description = "商品 SKU id", example = "102")
	public Long item_id;

	@Schema(description = "数量（DB 原样；库存不足内存钳到剩余库存，可能 0）", example = "1")
	public Long num;

	@Schema(description = "选中态（DB Boolean 原样；失效行批量置 false 回写）", example = "false")
	public Object is_checked;

	@Schema(description = "活动价（分；DataList 阶段覆写为 itemRow.price）", example = "9000")
	public Long price;

	@Schema(description = "原销售价（分；DataList/handle 覆写）", example = "10000")
	public Long sale_price;

	@Schema(description = "商品名（DataList 阶段覆写 itemRow.item_name）", example = "口罩")
	public String item_name;

	@Schema(description = "商品首图（firstPicString 字符串）", nullable = true)
	public String pics;
}
