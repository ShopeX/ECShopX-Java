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
 * 仅 OpenAPI 文档；删除满减满折——物理删除分支 data 快照
 * （MarketingActivityItemListActivityQuerySupport.buildActivityPayloadForItemList:78-124，**恒 40 键**，删除前快照）。
 * 与创建响应差异：rel_marketing_id/source_id 为字符串、无 ad_pic、shop_ids all→[]、marketing_name/desc 经多语言覆盖。
 * **物理删除前置：status 必须 waiting**，否则 422「该活动不能删除」。
 */
@Schema(name = "PromotionsMarketingDeleteSnapshotRow")
public class PromotionsMarketingDeleteSnapshotRowDoc {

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

}
