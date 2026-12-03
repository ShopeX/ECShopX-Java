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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；满减满折详情 data（MarketingActivityInfoService.getMarketingActivityInfo:84-224）。
 * 基座 buildActivityPayloadForItemList 40 键（start_time/end_time 覆盖为字符串 yyyy-MM-dd HH:mm:ss）
 * + ad_pic + 复合树 items/itemTreeLists/gifts/giftsItemLists/[storeLists]/rel_category_ids/item_category/
 * rel_tag_ids/tag_list/rel_brand_ids/brand_list + 条件 last_seconds。
 * storeLists 复用 DistributionAdminListRow（含 selfDeliveryRule）；itemTreeLists/giftsItemLists 用 PromotionsMarketingInfoSkuRow（去富化键，多规格 spec_items 嵌套）。
 * 副作用：无（只读 + 多表 lookup）；GET 不触发 @ShopLog。
 */
@Schema(name = "PromotionsMarketingInfoData", description = "满减满折详情（基座 40 + 复合树，上限约 53 键）")
public class PromotionsMarketingInfoDataDoc {

	@Schema(description = "活动 ID（字符串）", example = "1")
	public String marketing_id;

	@Schema(description = "活动类型", example = "full_minus")
	public String marketing_type;

	@Schema(description = "关联营销 ID（字符串，null→0）", example = "0")
	public String rel_marketing_id;

	@Schema(description = "活动名称", example = "双12满减")
	public String marketing_name;

	@Schema(description = "活动描述", example = "满100减10")
	public String marketing_desc;

	@Schema(description = "开始时间（**字符串 yyyy-MM-dd HH:mm:ss Shanghai**，getinfo 覆盖）", example = "2026-12-10 00:00:00")
	public String start_time;

	@Schema(description = "结束时间（字符串同格式）", example = "2026-12-13 00:00:00")
	public String end_time;

	@Schema(description = "开始日期时间（yyyy/MM/dd HH:mm:ss Shanghai）", example = "2026/12/10 00:00:00")
	public String start_date;

	@Schema(description = "结束日期时间（同格式）", example = "2026/12/13 00:00:00")
	public String end_date;

	@Schema(description = "发布时间（null/0→null）", example = "null")
	public Integer release_time;

	@Schema(description = "适用平台", example = "0")
	public Integer used_platform;

	@Schema(description = "适用范围 0-4", example = "1")
	public Integer use_bound;

	@Schema(description = "商品标签 ID 数组", example = "[]")
	public java.util.List<Object> tag_ids;

	@Schema(description = "品牌 ID 数组", example = "[]")
	public java.util.List<Object> brand_ids;

	@Schema(description = "适用店铺 0/1", example = "0")
	public Integer use_shop;

	@Schema(description = "店铺分段（all→[]；JSON 数组/逗号切分保留空段）", example = "[]")
	public java.util.List<Object> shop_ids;

	@Schema(description = "会员等级数组", example = "[]")
	public java.util.List<Object> valid_grade;

	@Schema(description = "会员人群标签数组", example = "[]")
	public java.util.List<Object> member_tag_ids;

	@Schema(description = "人群标签模式（可 null）", example = "null")
	public String member_tag_mode;

	@Schema(description = "规则条件类型", example = "totalfee")
	public String condition_type;

	@Schema(description = "活动规则（JSON 解析，整数归一 int）", example = "[]")
	public Object condition_value;

	@Schema(description = "按比例多次赠送（可 null）", example = "false")
	public Boolean in_proportion;

	@Schema(description = "上不封顶（可 null）", example = "false")
	public Boolean canjoin_repeat;

	@Schema(description = "参与次数限制（可 null）", example = "0")
	public Integer join_limit;

	@Schema(description = "包邮（可 null）", example = "false")
	public Boolean free_postage;

	@Schema(description = "促销标签（可 null）", example = "null")
	public String promotion_tag;

	@Schema(description = "审核状态（可 null）", example = "null")
	public String check_status;

	@Schema(description = "活动背景图（可 null）", example = "null")
	public String activity_background;

	@Schema(description = "导航栏颜色（可 null）", example = "null")
	public String navbar_color;

	@Schema(description = "时间背景颜色（可 null）", example = "null")
	public String timeBackgroundColor;

	@Schema(description = "审核原因（可 null）", example = "null")
	public String reason;

	@Schema(description = "商品类型（可 null）", example = "null")
	public String item_type;

	@Schema(description = "加价购标记（可 null）", example = "false")
	public Boolean is_increase_purchase;

	@Schema(description = "公司 ID（字符串）", example = "1")
	public String company_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "创建日期时间（yyyy/MM/dd HH:mm:ss）", example = "2026/12/04 08:00:00")
	public String created_date;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "来源类型（可 null）", example = "admin")
	public String source_type;

	@Schema(description = "来源 ID（字符串，null→0）", example = "0")
	public String source_id;

	@Schema(description = "运行时状态（end/ongoing/waiting）", example = "waiting")
	public String status;

	@Schema(description = "活动广告图（getinfo 增补，可 null）", example = "null")
	public String ad_pic;

	@Schema(description = "活动商品行数组（activityItemRowToMap + status，id ASC）", example = "")
	public java.util.List<PromotionsMarketingInfoItemDoc> items;

	@Schema(description = "活动商品多规格树（loadSkuItemsListForMarketingGift → MultiSpecItemsTreeFormatter：按 default_item_id 合并，多规格嵌套 spec_items；元素为 goods SKU 行去富化键；无商品 []）", example = "")
	public java.util.List<PromotionsMarketingInfoSkuRowDoc> itemTreeLists;

	@Schema(description = "赠品（full_gift=价0桶赠品行数组 PromotionsMarketingInfoGift；plus_price_buy=分组 PromotionsMarketingInfoGiftGroup；其他类型 []）", example = "")
	public java.util.List<Object> gifts;

	@Schema(description = "赠品 SKU（full_gift=价0桶 SKU 行；plus_price_buy=分组；其他 []）", example = "")
	public java.util.List<Object> giftsItemLists;

	@Schema(description = "【条件键：shop_ids 含非0店铺】店铺行数组（formatStoreRow：distributor 全字段 + store_address/store_name/phone/rate + selfDeliveryRule 自配送配置）", example = "")
	public java.util.List<cn.shopex.ecshopx.distribution.api.admin.v1.doc.DistributionAdminListRowDoc> storeLists;

	@Schema(description = "主分类 ID 数组（category_level=0；缺省 []）", example = "")
	public java.util.List<Long> rel_category_ids;

	@Schema(description = "子分类 ID 数组（category_level>0；缺省 []）", example = "")
	public java.util.List<Long> item_category;

	@Schema(description = "= tag_ids（别名）", example = "")
	public java.util.List<Object> rel_tag_ids;

	@Schema(description = "商品标签详情数组（itemsTagToRow 恒 13 键）", example = "")
	public java.util.List<PromotionsMarketingInfoTagDoc> tag_list;

	@Schema(description = "= brand_ids（别名）", example = "")
	public java.util.List<Object> rel_brand_ids;

	@Schema(description = "品牌详情数组（itemsAttributeToRow 恒 7 键，仅 brand）", example = "")
	public java.util.List<PromotionsMarketingInfoBrandDoc> brand_list;

	@Schema(description = "【条件键：status=ongoing】距结束剩余秒数", example = "3600")
	public Integer last_seconds;

}
