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
 * 仅 OpenAPI 文档；满减满折列表行（MarketingActivityListService.getMarketingActivityList:151-165）。
 * 基座 buildActivityPayloadForItemList 40 键 + items/itemTreeLists 恒 [] + gifts/giftsItemLists（attachGiftsForPage）
 * + source_name/edit_btn/member_grade（applySourceNames/applyMemberGradeAndEditBtn）+ 条件 last_seconds
 * = **47 键基础，上限 48**。marketing_name/desc 经多语言覆盖。marketing_id DESC DB 分页。
 */
@Schema(name = "PromotionsMarketingListRow", description = "满减满折列表行（47 键基础，上限 48）")
public class PromotionsMarketingListRowDoc {

	@Schema(description = "活动 ID（**字符串**）", example = "1")
	public String marketing_id;

	@Schema(description = "活动类型", example = "full_minus")
	public String marketing_type;

	@Schema(description = "关联营销 ID（**字符串**，null→0）", example = "0")
	public String rel_marketing_id;

	@Schema(description = "活动名称（多语言 title 翻译非空白时覆盖）", example = "双12满减")
	public String marketing_name;

	@Schema(description = "活动描述（多语言 description 翻译非空白时覆盖）", example = "满100减10")
	public String marketing_desc;

	@Schema(description = "开始时间（Unix 秒）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "开始日期时间（yyyy/MM/dd HH:mm:ss Shanghai）", example = "2026/12/10 00:00:00")
	public String start_date;

	@Schema(description = "结束日期时间（同格式）", example = "2026/12/13 00:00:00")
	public String end_date;

	@Schema(description = "发布时间（null/0 → null）", example = "null")
	public Integer release_time;

	@Schema(description = "适用平台（0 全场 1 PC 2 小程序 3 H5）", example = "0")
	public Integer used_platform;

	@Schema(description = "适用范围（0-4）", example = "1")
	public Integer use_bound;

	@Schema(description = "商品标签 ID 数组（持久化 JSON 解析；空/非法 []）", example = "[]")
	public java.util.List<Object> tag_ids;

	@Schema(description = "品牌 ID 数组（同上）", example = "[]")
	public java.util.List<Object> brand_ids;

	@Schema(description = "适用店铺（0/1）", example = "0")
	public Integer use_shop;

	@Schema(description = "店铺分段（all → []；JSON 数组 → 字符串元素；否则逗号切分保留空段）", example = "[\"\",\"0\",\"\"]")
	public java.util.List<Object> shop_ids;

	@Schema(description = "会员等级数组（解析；缺省 []）", example = "[]")
	public java.util.List<Object> valid_grade;

	@Schema(description = "会员人群标签数组（解析；缺省 []）", example = "[]")
	public java.util.List<Object> member_tag_ids;

	@Schema(description = "人群标签模式（include/exclude；可 null）", example = "null")
	public String member_tag_mode;

	@Schema(description = "规则条件类型（totalfee/quantity）", example = "totalfee")
	public String condition_type;

	@Schema(description = "活动规则（持久化 JSON 解析，整数值归一 int；非法 JSON 原样字符串；空 []）", example = "[{\"full\":\"100.00\",\"minus\":\"10.00\"}]")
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

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String company_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "创建日期时间（yyyy/MM/dd HH:mm:ss Shanghai）", example = "2026/12/04 08:00:00")
	public String created_date;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "来源类型（可 null）", example = "admin")
	public String source_type;

	@Schema(description = "来源 ID（**字符串**，null→0）", example = "0")
	public String source_id;

	@Schema(description = "运行时状态（**物理删除仅限 waiting**；end/ongoing/waiting）", example = "waiting")
	public String status;

	@Schema(description = "恒 []（列表不展开活动商品）", example = "")
	public java.util.List<Object> items;

	@Schema(description = "恒 []（列表不展开 SKU 树）", example = "")
	public java.util.List<Object> itemTreeLists;

	@Schema(description = "赠品（full_gift=价0桶赠品行 PromotionsMarketingListGift；plus_price_buy=分组 PromotionsMarketingInfoGiftGroup；其他/无赠品 []；恒在）", example = "")
	public java.util.List<Object> gifts;

	@Schema(description = "赠品 SKU（full_gift=价0桶 PromotionsMarketingInfoSkuRow+gift_num/without_return；plus_price_buy=分组；其他 []；恒在）", example = "")
	public java.util.List<Object> giftsItemLists;

	@Schema(description = "来源店铺名（source_type=distributor 且查有 → 店铺名；否则空串；恒在）", example = "")
	public String source_name;

	@Schema(description = "可编辑标记（Y/N：source_id==操作者店铺 或 staff+平台 → Y）", example = "Y")
	public String edit_btn;

	@Schema(description = "会员等级名数组（valid_grade 逐项映射 membercard/vip 等级名，查无 null 元素；valid_grade 空 → []）", example = "")
	public java.util.List<String> member_grade;

	@Schema(description = "【条件键：status=ongoing】距结束剩余秒数", example = "3600")
	public Integer last_seconds;

}
