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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购购物车**有效行**（salesperson front cartdatalist →
 * SalespersonCartDataListService.buildCartdataList → SalespersonCartHandleValidCartService.handle
 * → SalespersonDistributorCartFormatAndTotalService.apply）。
 *
 * <p>键来源三段：购物车行 10 键（含 shop_id）+ handle 追加 27 键 + 条件键
 * （is_prescription、促销/会员价/当前活动增强）。
 *
 * <p>**内存修正不回写**：num &gt; 库存时按剩余库存参与计价（**不写库**）；
 * num ≤0 且仍有库存时**回写为 1**；失效行（商品缺失/店铺不可用/上架状态不符/跨境 type=1/库存为 0）
 * 归入 invalid_cart 并**批量回写 is_checked=false**。
 *
 * <p>**未合并的键**：当前活动响应中的 {@code info} / {@code groups_list} **不会**并入本行
 * （mergeActivityOntoRow 只接受 activity / limited / seckill 开头的前缀，以及 {@code list}、{@code promotion_id}）。
 * 同理 {@code {lv_type}_price} 动态会员价键也不满足前缀过滤，本行不出现。
 */
@Schema(name = "SalespersonFrontCartListLine", description = "购物车有效行（37 固定键 + 7 条件键）")
public class SalespersonFrontCartListLineDoc {

	@Schema(description = "购物车行 ID", example = "8001")
	public Long cart_id;

	@Schema(description = "导购员 ID（取自鉴权结果）", example = "301")
	public Long salesperson_id;

	@Schema(description = "商品 SKU ID", example = "1001")
	public Long item_id;

	@Schema(description = "组合商品明细（新增端点恒空串）", example = "")
	public String package_items;

	@Schema(description = "数量（**库存不足时内存下调为剩余库存，不回写**；≤0 且有库存时回写为 1）", example = "2")
	public Long num;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "是否选中（**失效行会被批量回写为 false**）", example = "true")
	public Boolean is_checked;

	@Schema(description = "店铺 ID", example = "12")
	public Long distributor_id;

	@Schema(description = "特殊类型（空 → normal）", example = "normal")
	public String special_type;

	@Schema(description = "店铺 ID（= distributor_id，null → 0；**分组桶键**）", example = "12")
	public Long shop_id;

	@Schema(description = "店铺类型（缺省 distributor）", example = "distributor")
	public String shop_type;

	@Schema(description = "销售价（取 SKU 行 sale_price）", example = "9900")
	public Object sale_price;

	@Schema(description = "是否最终价（**恒 false**）", example = "false")
	public Boolean is_last_price;

	@Schema(description = "单价（分；取 SKU 行 price）", example = "9900")
	public Object price;

	@Schema(description = "行优惠（**恒 0**，促销汇总在店铺桶层）", example = "0")
	public Integer discount_fee;

	@Schema(description = "行小计（price × num）", example = "19800")
	public Long total_fee;

	@Schema(description = "可售库存（门店替换后）", example = "100")
	public Long store;

	@Schema(description = "市场价（分）", example = "19900")
	public Object market_price;

	@Schema(description = "商品简介", example = "")
	public Object brief;

	@Schema(description = "商品类型", example = "normal")
	public Object item_type;

	@Schema(description = "上架状态", example = "onsale")
	public Object approve_status;

	@Schema(description = "商品名（null → 空串）", example = "示例商品")
	public String item_name;

	@Schema(description = "**首图字符串**（spec_image_url 优先，否则 pics 首元素；无 → 空串）", example = "https://cdn.example.com/1.jpg")
	public String pics;

	@Schema(description = "规格描述（null → 空串）", example = "红色 L")
	public String item_spec_desc;

	@Schema(description = "父行 ID（**恒 0**）", example = "0")
	public Integer parent_id;

	@Schema(description = "货品 ID（≤0 时回落 item_id）", example = "2001")
	public Long goods_id;

	@Schema(description = "查询会员 ID（入参 user_id，缺省 0）", example = "0")
	public Long user_id;

	@Schema(description = "商品分类", example = "1")
	public Object item_category;

	@Schema(description = "商品类型码（null → 0；**=1 跨境行会被判为失效**）", example = "0")
	public Object type;

	@Schema(description = "跨境税率（null → 字符串 \"0\"）", example = "0")
	public Object crossborder_tax_rate;

	@Schema(description = "税则 ID（null → 0）", example = "0")
	public Object taxstrategy_id;

	@Schema(description = "税号（null → 0）", example = "0")
	public Object taxation_num;

	@Schema(description = "原产国 ID（null → 空串）", example = "")
	public Object origincountry_id;

	@Schema(description = "是否药品", example = "0")
	public Integer is_medicine;

	@Schema(description = "起购数（null → 0）", example = "0")
	public Object start_num;

	@Schema(description = "原产国名（**恒空串**）", example = "")
	public String origincountry_name;

	@Schema(description = "原产国国旗（**恒空串**）", example = "")
	public String origincountry_img_url;


	// ── 条件键 ──


	@Schema(description = "**条件键（is_medicine=1）**：是否处方药（medicine_data.is_prescription 优先，否则行 is_prescription，都无 → 0）", example = "0")
	public Object is_prescription;

	@Schema(description = "**条件键**：命中的促销标签数组（元素 tag_type + 条件 promotion_id/activity_price/start_time/end_time/item_id，见 PromotionsRecommendLikePromotionTag）", example = "[{\"tag_type\":\"limited_time_sale\",\"activity_price\":9000}]")
	public Object promotion_activity;

	@Schema(description = "**条件键**：活动价（分；促销标签或当前活动分支写入）", example = "9000")
	public Object activity_price;

	@Schema(description = "**条件键（user_id>0 且命中等级）**：会员等级名", example = "普通会员")
	public String member_grade_name;

	@Schema(description = "**条件键（user_id>0 且等级定制价/折扣命中）**：会员价（分）", example = "9500")
	public Object member_price;

	@Schema(description = "**条件键（命中当前活动）**：seckill / limited_time_sale / group / limited_buy", example = "limited_time_sale")
	public String activity_type;

	@Schema(description = "**条件键（命中当前活动）**：**动态键 = item_id 字符串** → 活动单元格（秒杀/限时特惠含 seckill_id、activity_price；拼团含 act_price；限购含 item_id/limit_num/price/sales_store）", example = "{\"1001\":{\"activity_price\":9000}}")
	public Object list;
}
