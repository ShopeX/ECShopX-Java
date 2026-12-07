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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；加价购商品成功信封（标准 ApiResult，promotions front
 * MarketingActivityController.getPlusPriceBuyItem → PlusPriceBuyItemListService.getPlusPriceBuyItem
 * + 控制器追加 cur）。
 *
 * <p>证据：data 恒 4 键 {list, total_count, promotion_activity, cur}。
 * **marketing_id 缺失/解析失败/&lt;1 时控制器直接返回 data=[]**（早于鉴权与公司解析）。
 * 活动不存在或 marketing_type≠plus_price_buy → 嵌入 422「活动不存在」。
 *
 * <p>**PHP 兼容线格式**：行内除 nospec/without_return/is_checked（保持布尔）与 plus_price/gift_num（保持原值）外，
 * **其余标量一律转字符串**（Boolean→"1"/"0"，Number→toString），嵌套 Map/List 递归同规则。
 * promotion_activity  likewise 多为字符串（见其字段说明）。
 *
 * <p>行 = 赠品配置 16 键 + 命中 SKU 时并入 SKU 行键（并追加 plus_price=配置 price）+ 条件 is_checked
 * （Redis 中该用户该活动已选中的 item_id 命中时为 true）。
 *
 * <p>副作用：无写库（读 Redis 选中项）。
 */
@Schema(name = "PromotionsFrontPlusPriceBuyItemListSuccessEnvelope")
public class PromotionsFrontPlusPriceBuyItemListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "加价购数据（恒 4 键）")
	public PromotionsFrontPlusPriceBuyDataDoc data;

	@Schema(name = "PromotionsFrontPlusPriceBuyData")
	public static class PromotionsFrontPlusPriceBuyDataDoc {

		@ArraySchema(
				arraySchema = @Schema(description = "加价购商品行（赠品配置 + SKU 合并；无记录 → []）"),
				schema = @Schema(implementation = PromotionsFrontPlusPriceBuyRowDoc.class))
		public List<PromotionsFrontPlusPriceBuyRowDoc> list;

		@Schema(description = "赠品配置总数（超 int 上限截断）", example = "2")
		public Integer total_count;

		@Schema(description = "加价购活动信息")
		public PromotionsFrontPlusPriceBuyActivityDoc promotion_activity;

		@Schema(description = "公司默认币种（无币种行 → {}）")
		public PromotionsFrontMarketingItemListSuccessEnvelopeDoc.PromotionsFrontMarketingItemCurDoc cur;
	}

	/**
	 * 行：赠品配置 16 键（giftRowToMap）+ 条件 is_checked + 命中 SKU 时的 plus_price 与 SKU 行键。
	 * **除 nospec/without_return/is_checked/plus_price/gift_num 外，值一律字符串化**。
	 */
	@Schema(
			name = "PromotionsFrontPlusPriceBuyRow",
			description =
					"加价购商品行（赠品配置 16 键 + 条件 is_checked/plus_price + 命中 SKU 时并入 SKU 键；"
							+ "**多数标量字符串化**，样例 {\"id\":\"701\",\"item_id\":\"1002\",\"price\":\"0\",\"gift_num\":1}）")
	public static class PromotionsFrontPlusPriceBuyRowDoc {

		@Schema(description = "赠品配置 ID（**字符串化**）", example = "701")
		public String id;

		@Schema(description = "活动 ID（**字符串化**）", example = "12")
		public String marketing_id;

		@Schema(description = "商品 ID（**字符串化**）", example = "1002")
		public String item_id;

		@Schema(description = "商品类型", example = "normal")
		public String item_type;

		@Schema(description = "商品名称", example = "加价购商品")
		public String item_name;

		@Schema(description = "配置价（**字符串化**；null → \"0\"）", example = "990")
		public String price;

		@Schema(description = "库存（**字符串化**；null → \"0\"）", example = "100")
		public String store;

		@Schema(description = "可购数量（**保持原值不字符串化**）", example = "1")
		public Integer gift_num;

		@Schema(description = "商品图数组（JSON 解析；空/非法 → [\"null\"]）", example = "[\"https://cdn.example.com/g.jpg\"]")
		public Object pics;

		@Schema(description = "是否不可退（**保持布尔**）", example = "false")
		public Boolean without_return;

		@Schema(description = "条件类型", example = "totalfee")
		public String condition_type;

		@Schema(description = "门槛文案（totalfee → 元两位小数字符串；否则原值字符串）", example = "100.00")
		public String filter_full;

		@Schema(description = "规格描述", example = "")
		public String item_spec_desc;

		@Schema(description = "公司 ID（**字符串化**）", example = "38")
		public String company_id;

		@Schema(description = "创建时间（**字符串化** Unix 秒）", example = "1765123200")
		public String created;

		@Schema(description = "更新时间（**字符串化** Unix 秒）", example = "1765123200")
		public String updated;

		@Schema(
				description = "是否已选中（**条件键**：Redis 记录的选中 item_id 与本行一致时出现，**保持布尔 true**）",
				example = "true")
		public Boolean is_checked;

		@Schema(
				description = "加价购价格（**条件键**：命中 SKU 时出现，值取配置 price 原值，**不字符串化**）",
				example = "990")
		public Object plus_price;

		// ── 命中 SKU 时并入的商品行键（loadSkuItemsListForMarketingGift → itemsRowToMap + 富化）──
		// 这些键**只在赠品 item_id 命中 SKU 时出现**，且除 nospec 外同样被字符串化。

		@Schema(description = "是否无规格（**条件键**：命中 SKU 时出现；**保持布尔**）", example = "true")
		public Boolean nospec;

		@Schema(description = "货品 ID（**条件键**，字符串化）", example = "2002")
		public String goods_id;

		@Schema(description = "上架状态（**条件键**）", example = "onsale")
		public String approve_status;

		@Schema(description = "市场价（**条件键**，字符串化，单位分）", example = "19900")
		public String market_price;

		@Schema(description = "商品简介（**条件键**）", example = "简介")
		public String brief;

		@Schema(description = "商品分类 key（**条件键**）", example = "1-2")
		public String item_category;

		@Schema(description = "商品类型码（**条件键**，字符串化）", example = "0")
		public String type;

		@Schema(description = "品牌 logo（**条件键**；null → 空串）", example = "")
		public String brand_logo;

		@Schema(description = "门店 ID（**条件键**，字符串化；null → \"0\"）", example = "0")
		public String distributor_id;

		@Schema(description = "是否赠品（**条件键**，字符串化 \"1\"/\"0\"）", example = "0")
		public String is_gift;

		@Schema(description = "起购数量（**条件键**，字符串化）", example = "1")
		public String start_num;

		@Schema(description = "默认 SKU 商品 ID（**条件键**，字符串化）", example = "1002")
		public String default_item_id;

		@Schema(description = "物流库存（**条件键**，字符串化；服务写死 0）", example = "0")
		public String logistics_store;

		@Schema(description = "规格数组（**条件键**；无规格 → []）", example = "[]")
		public Object item_spec;

		@Schema(description = "类型标签数组（**条件键**；无 → []）", example = "[]")
		public Object type_labels;

		@Schema(description = "药品摘要（**条件键**；无药品数据 → {}）", example = "{}")
		public Object medicine_data;
	}

	/** promotion_activity：多为字符串化的活动字段 + left_time（数值秒）。 */
	@Schema(
			name = "PromotionsFrontPlusPriceBuyActivity",
			description = "加价购活动信息（32 键；**多数标量字符串化**，布尔转 \"1\"/\"0\"）")
	public static class PromotionsFrontPlusPriceBuyActivityDoc {

		@Schema(description = "活动 ID（字符串）", example = "12")
		public String marketing_id;

		@Schema(description = "活动类型（恒 plus_price_buy）", example = "plus_price_buy")
		public String marketing_type;

		@Schema(description = "关联活动 ID（字符串，null → \"0\"）", example = "0")
		public String rel_marketing_id;

		@Schema(description = "活动名称", example = "加价购")
		public String marketing_name;

		@Schema(description = "广告图", example = "")
		public String ad_pic;

		@Schema(description = "活动描述", example = "")
		public String marketing_desc;

		@Schema(description = "开始时间（**字符串** Unix 秒；null → \"0\"）", example = "1765296000")
		public String start_time;

		@Schema(description = "结束时间（**字符串** Unix 秒；null → \"0\"）", example = "1765555200")
		public String end_time;

		@Schema(description = "发布时间（**字符串**；0/null → null）", example = "1765296000")
		public String release_time;

		@Schema(description = "适用平台（字符串；null → \"0\"）", example = "0")
		public String used_platform;

		@Schema(description = "商品范围（字符串；null → \"0\"）", example = "1")
		public String use_bound;

		@Schema(description = "标签 ID（**DB JSON 字符串原样**；null → \"[]\"）", example = "[]")
		public String tag_ids;

		@Schema(description = "品牌 ID（**DB JSON 字符串原样**；null → \"[]\"）", example = "[]")
		public String brand_ids;

		@Schema(description = "门店范围（字符串；null → \"0\"）", example = "0")
		public String use_shop;

		@Schema(description = "门店 ID（**DB 原样字符串**；null → 空串）", example = "")
		public String shop_ids;

		@Schema(description = "适用等级（**DB 原样字符串**；null → 空串）", example = "")
		public String valid_grade;

		@Schema(description = "条件类型", example = "totalfee")
		public String condition_type;

		@Schema(description = "条件值（**DB JSON 字符串原样**；null → 空串）", example = "")
		public String condition_value;

		@Schema(description = "是否按比例（**\"1\"/\"0\" 字符串**）", example = "0")
		public String in_proportion;

		@Schema(description = "活动背景图", example = "")
		public String activity_background;

		@Schema(description = "导航栏颜色", example = "")
		public String navbar_color;

		@Schema(description = "倒计时背景色（camelCase 键）", example = "")
		public String timeBackgroundColor;

		@Schema(description = "是否可重复参与（\"1\"/\"0\"）", example = "0")
		public String canjoin_repeat;

		@Schema(description = "参与次数限制（字符串；null → \"0\"）", example = "0")
		public String join_limit;

		@Schema(description = "是否包邮（\"1\"/\"0\"）", example = "0")
		public String free_postage;

		@Schema(description = "促销标签", example = "加价购")
		public String promotion_tag;

		@Schema(description = "审核状态", example = "agree")
		public String check_status;

		@Schema(description = "审核原因", example = "")
		public String reason;

		@Schema(description = "关联商品类型", example = "normal")
		public String item_type;

		@Schema(description = "是否加价购（**保持原布尔/可 null**）", example = "true")
		public Boolean is_increase_purchase;

		@Schema(description = "公司 ID（字符串）", example = "38")
		public String company_id;

		@Schema(description = "创建时间（字符串；null → \"0\"）", example = "1765123200")
		public String created;

		@Schema(description = "更新时间（字符串；null → \"0\"）", example = "1765123200")
		public String updated;

		@Schema(description = "来源类型", example = "")
		public String source_type;

		@Schema(description = "来源 ID（字符串，null → \"0\"）", example = "0")
		public String source_id;

		@Schema(description = "距结束剩余秒数（**数值**，可为负）", example = "86400")
		public Long left_time;
	}
}