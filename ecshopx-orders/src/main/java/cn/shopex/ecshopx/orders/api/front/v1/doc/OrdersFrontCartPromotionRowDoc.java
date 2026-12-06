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
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；购物车行 promotions 元素（营销活动行去 items 键）。
 * 证据：SkuValidMarketingActivityService.buildActivityRow:517-587（46 键）+ full_gift/plus_price_buy 附加键
 * （applyFullGiftGiftsForSkuRow → gifts；applyPlusPriceBuyGiftsForSkuRow → gifts/giftsItemLists/plusitems）；
 * attachPromotions 拷贝后 remove("items")。marketing_id/rel_marketing_id/company_id/source_id 字符串化；
 * start_date/end_date yyyy-MM-dd HH:mm:ss（上海时区，0 → ""）；status ongoing 时 last_seconds；userId>0 时 usedCount（Redis）。
 */
@Schema(name = "OrdersFrontCartPromotionRow", description = "行可用营销活动（buildActivityRow 去 items；full_gift/plus_price_buy 附赠品键）")
public class OrdersFrontCartPromotionRowDoc {

	@Schema(description = "活动 ID（字符串）", example = "12")
	public String marketing_id;

	@Schema(description = "活动类型（full_minus/full_discount/full_gift/self_select/plus_price_buy 等）", example = "full_minus")
	public String marketing_type;

	@Schema(description = "活动名", example = "满100减10")
	public String marketing_name;

	@Schema(description = "活动描述（可 null）", example = "null")
	public String marketing_desc;

	@Schema(description = "开始时间（Unix 秒，null → 0）", example = "1765332000")
	public Integer start_time;

	@Schema(description = "结束时间（Unix 秒，null → 0）", example = "1765339200")
	public Integer end_time;

	@Schema(description = "发布时间（Unix 秒；0/null → null）", example = "1765328400")
	public Integer release_time;

	@Schema(description = "适用平台（缺省 0）", example = "0")
	public Integer used_platform;

	@Schema(description = "适用范围（0=全部商品；1=指定商品）", example = "1")
	public Integer use_bound;

	@Schema(description = "适用店铺模式（缺省 0）", example = "0")
	public Integer use_shop;

	@Schema(description = "适用店铺 ID 数组（空/all → [\"all\"]）")
	public List<String> shop_ids;

	@Schema(description = "适用会员等级（JSON 解码数组；空 []）")
	public List<Object> valid_grade;

	@Schema(description = "条件类型（totalfee/quantity）", example = "totalfee")
	public String condition_type;

	@Schema(description = "条件值（DB JSON 解码：数组元素 {full,minus}/{full,discount}/{full}/{full,price} 或 Map；空/非法 []）",
			example = "[{\"full\":10000,\"minus\":1000}]")
	public Object condition_value;

	@Schema(description = "可否重复参与（缺省 false）", example = "false")
	public Boolean canjoin_repeat;

	@Schema(description = "参与上限（缺省 0=不限）", example = "0")
	public Integer join_limit;

	@Schema(description = "是否包邮（缺省 false）", example = "false")
	public Boolean free_postage;

	@Schema(description = "活动标签文案（可 null）", example = "满减")
	public String promotion_tag;

	@Schema(description = "审核状态（缺省 agree）", example = "agree")
	public String check_status;

	@Schema(description = "审核原因（可 null）", example = "null")
	public String reason;

	@Schema(description = "商品类型（缺省 normal）", example = "normal")
	public String item_type;

	@Schema(description = "是否加价购活动（可 null）", example = "null")
	public Boolean is_increase_purchase;

	@Schema(description = "活动图（可 null）", example = "null")
	public String ad_pic;

	@Schema(description = "标签 ID 数组（JSON 解码；空 []）")
	public List<Object> tag_ids;

	@Schema(description = "品牌 ID 数组（JSON 解码；空 []）")
	public List<Object> brand_ids;

	@Schema(description = "是否按比例叠加（缺省 false）", example = "false")
	public Boolean in_proportion;

	@Schema(description = "关联活动 ID（字符串；null → \"0\"）", example = "0")
	public String rel_marketing_id;

	@Schema(description = "活动背景（可 null）", example = "null")
	public String activity_background;

	@Schema(description = "导航栏颜色（可 null）", example = "null")
	public String navbar_color;

	@Schema(description = "时间背景色（可 null）", example = "null")
	public String timeBackgroundColor;

	@Schema(description = "公司 ID（字符串）", example = "38")
	public String company_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;

	@Schema(description = "来源类型（可 null）", example = "admin")
	public String source_type;

	@Schema(description = "来源 ID（字符串；null → \"0\"）", example = "0")
	public String source_id;

	@Schema(description = "适用等级名数组（valid_grade 命中会员卡/付费会员等级名；空 []）")
	public List<String> member_grade;

	@Schema(description = "规则文案（SkuMarketingActivityRuleFormatterRegistry：如「消费满100元，减10元;」；self_select 列表形态 \"\"）", example = "消费满100元，减10元;")
	public String condition_rules;

	@Schema(description = "开始日期（yyyy-MM-dd HH:mm:ss 上海时区；0 → \"\"）", example = "2026-12-10 10:00:00")
	public String start_date;

	@Schema(description = "结束日期（yyyy-MM-dd HH:mm:ss；0 → \"\"）", example = "2026-12-10 12:00:00")
	public String end_date;

	@Schema(description = "状态（end/ongoing/waiting）", example = "ongoing")
	public String status;

	@Schema(description = "剩余秒数（**仅 status=ongoing**）", example = "3600")
	public Integer last_seconds;

	@Schema(description = "当前用户已参与次数（**userId>0 恒在**；Redis MarketingUserJoinNum，无记录 0）", example = "0")
	public Integer usedCount;

	@Schema(description = "赠品（**条件**：full_gift=活动关联行+gift 合并数组；plus_price_buy=按加价分桶 {price,gift_item} 数组）", example = "")
	public Object gifts;

	@Schema(description = "赠品 SKU 分桶（**条件**：仅 plus_price_buy；{price,gift_item} 数组，gift_item=去富化 SKU 行）", example = "")
	public Object giftsItemLists;

	@Schema(description = "加价购商品分桶（**条件**：仅 plus_price_buy；同 gifts）", example = "")
	public Object plusitems;

	@Schema(name = "OrdersFrontCartPromotionRelItem", description = "活动关联商品行（activityItemRowToMap，id/marketing_id/company_id/item_id/goods_id 非 null 才出现 + 15 恒在键）")
	public static class OrdersFrontCartPromotionRelItemDoc {

		@Schema(description = "关联行 ID（非 null 才出现）", example = "1")
		public Long id;

		@Schema(description = "活动 ID（非 null 才出现）", example = "12")
		public Long marketing_id;

		@Schema(description = "公司 ID（非 null 才出现）", example = "38")
		public Long company_id;

		@Schema(description = "SKU ID（非 null 才出现）", example = "1001")
		public Long item_id;

		@Schema(description = "货品 SPU ID（非 null 才出现）", example = "501")
		public Long goods_id;

		@Schema(description = "是否展示（缺省 true）", example = "true")
		public Boolean is_show;

		@Schema(description = "规格描述（可 null）", example = "颜色:红")
		public String item_spec_desc;

		@Schema(description = "活动类型（可 null）", example = "full_minus")
		public String marketing_type;

		@Schema(description = "商品类型（缺省 normal）", example = "normal")
		public String item_type;

		@Schema(description = "商品名（可 null）", example = "示例商品")
		public String item_name;

		@Schema(description = "活动价（分；缺省 0）", example = "0")
		public Integer price;

		@Schema(description = "简介（可 null）", example = "null")
		public String item_brief;

		@Schema(description = "图片 JSON 原串（可 null）", example = "null")
		public String pics;

		@Schema(description = "活动标签（可 null）", example = "null")
		public String promotion_tag;

		@Schema(description = "开始时间（Unix 秒）", example = "1765332000")
		public Integer start_time;

		@Schema(description = "结束时间（Unix 秒）", example = "1765339200")
		public Integer end_time;

		@Schema(description = "状态（缺省 true）", example = "true")
		public Boolean status;

		@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
		public Integer updated;

		@Schema(description = "赠品合并（**条件**：full_gift gifts 元素命中赠品配置；16 键赠品实体 Map）", example = "")
		public Map<String, Object> gift;
	}
}