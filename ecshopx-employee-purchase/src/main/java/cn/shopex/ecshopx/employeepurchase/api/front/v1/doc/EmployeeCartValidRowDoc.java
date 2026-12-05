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
 * 仅 OpenAPI 文档；内购购物车有效行（EmployeePurchaseCartHandleValidCartService.handle 显式构造 + applyPhpCartLineFieldTypes 字符串化 + attachItemLimitFields）。
 * PHP_CART_LINE_STRING_KEYS 17 键强制 String；market_price null/0 → 字符串 0；type=1 的行被 handle 跳过；is_prescription 仅 is_medicine=1 出现；limit/aggregate 4 键来自活动商品行与已购聚合。
 */
@Schema(name = "EmployeeCartValidRow", description = "有效购物车行（40 键，含条件 is_prescription）")
public class EmployeeCartValidRowDoc {

	@Schema(description = "购物车行 id（PHP 字符串化）", example = "1001")
	public String cart_id;

	@Schema(description = "公司 id（PHP 字符串化）", example = "11")
	public String company_id;

	@Schema(description = "企业 id（PHP 字符串化）", example = "2")
	public String enterprise_id;

	@Schema(description = "活动 id（PHP 字符串化）", example = "5")
	public String activity_id;

	@Schema(description = "用户 id（handle 覆写为当前 userId；PHP 字符串化）", example = "101")
	public String user_id;

	@Schema(description = "店铺类型（恒 employee_purchase）", example = "employee_purchase")
	public String shop_type;

	@Schema(description = "店铺 id（恒 0）", example = "0")
	public Long shop_id;

	@Schema(description = "商品 SKU id（PHP 字符串化）", example = "101")
	public String item_id;

	@Schema(description = "数量（PHP 字符串化；超库存内存钳到剩余库存；≤0 有库存置 1 回写）", example = "2")
	public String num;

	@Schema(description = "选中态（truthyChecked 归一 Boolean）", example = "true")
	public Boolean is_checked;

	@Schema(description = "活动价（分；itemRow.price 覆写；PHP 字符串化）", example = "9000")
	public String price;

	@Schema(description = "原销售价（分；PHP 字符串化）", example = "10000")
	public String sale_price;

	@Schema(description = "市场价（分；null/0 → 字符串 0；PHP 字符串化）", example = "12000")
	public String market_price;

	@Schema(description = "商品名（null → 空串）", example = "口罩")
	public String item_name;

	@Schema(description = "商品首图（firstPicForCart 取数组首元素字符串）", nullable = true)
	public String pics;

	@Schema(description = "规格描述（nzString；null → 空串）", example = "")
	public String item_spec_desc;

	@Schema(description = "产品 SPU id（>0 取 goods_id 否则 item_id；PHP 字符串化）", example = "11")
	public String goods_id;

	@Schema(description = "商品类型（null → 0；PHP 字符串化；type=1 行被跳过不入 valid）", example = "0")
	public String type;

	@Schema(description = "计税数量（null → 0；PHP 字符串化）", example = "0")
	public String taxation_num;

	@Schema(description = "税策略 id（null → 0；PHP 字符串化）", example = "0")
	public String taxstrategy_id;

	@Schema(description = "原产国 id（null → 空串；PHP 字符串化）", example = "")
	public String origincountry_id;

	@Schema(description = "是否药品（0/1；PHP 字符串化）", example = "0")
	public String is_medicine;

	@Schema(description = "起购数量（null → 0；PHP 字符串化）", example = "0")
	public String start_num;

	@Schema(description = "是否末档价（恒 false）", example = "false")
	public Boolean is_last_price;

	@Schema(description = "优惠金额（恒 0）", example = "0")
	public Integer discount_fee;

	@Schema(description = "行小计（分；price × num）", example = "18000")
	public Long total_fee;

	@Schema(description = "库存（itemRow.store：活动库存覆写后值）", example = "50")
	public Long store;

	@Schema(description = "商品简介（itemRow.brief，可 null）", nullable = true)
	public String brief;

	@Schema(description = "商品类型串（normal/services 等；空 → services）", example = "normal")
	public String item_type;

	@Schema(description = "商品状态（onsale/offline_sale 才入 valid）", example = "onsale")
	public String approve_status;

	@Schema(description = "父商品 id（恒 0）", example = "0")
	public Integer parent_id;

	@Schema(description = "商品分类（itemRow.item_category，可 null）", nullable = true)
	public String item_category;

	@Schema(description = "跨境税率（null → 字符串 0）", example = "0")
	public String crossborder_tax_rate;

	@Schema(description = "是否处方药（**仅 is_medicine=1**；medicine_data 优先，null → 0）", example = "0")
	public Object is_prescription;

	@Schema(description = "原产国名（恒空串）", example = "")
	public String origincountry_name;

	@Schema(description = "原产国图（恒空串）", example = "")
	public String origincountry_img_url;

	@Schema(description = "每人限购数量（activity_items.limit_num；null/无 → 0）", example = "2")
	public Integer limit_num;

	@Schema(description = "每人限额（分；activity_items.limit_fee；null/无 → 0）", example = "50000")
	public Integer limit_fee;

	@Schema(description = "已购数量（aggregate.aggregate_num；null/无 → 0）", example = "0")
	public Integer aggregate_num;

	@Schema(description = "已用额度（分；aggregate_fee；null/无 → 0）", example = "0")
	public Integer aggregate_fee;
}
