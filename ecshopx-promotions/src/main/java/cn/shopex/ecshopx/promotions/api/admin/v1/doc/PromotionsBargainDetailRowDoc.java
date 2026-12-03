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
 * 仅 OpenAPI 文档；助力详情行（BargainPromotionCreateService.toBargainListRow:730-757，恒 23 键；列表行同构）。
 * 类型证据 BargainPromotions 域。title/ad_pic 经多语言非空覆盖。
 * bargain_range：DB JSON 解析（数组→数组；非空对象→对象；空/null/非法→[]）；
 * people_range：JSON Map 解析（空→null；**非法 JSON → 422「数据解析失败」**）；
 * help_pics：JSON 字符串数组（空→[]；非法 → 422「数据解析失败」）。
 */
@Schema(name = "PromotionsBargainDetailRow")
public class PromotionsBargainDetailRowDoc {

	@Schema(description = "助力活动 ID", example = "1")
	public Long bargain_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "活动名称（多语言非空覆盖）", example = "砍价购")
	public String title;

	@Schema(description = "活动广告图（多语言非空覆盖，可 null）", example = "null")
	public String ad_pic;

	@Schema(description = "商品名称", example = "示例商品")
	public String item_name;

	@Schema(description = "商品图片（原样字符串，可 null）", example = "null")
	public String item_pics;

	@Schema(description = "商品简介（可 null）", example = "null")
	public String item_intro;

	@Schema(description = "原价（分）", example = "2000")
	public Integer mkt_price;

	@Schema(description = "购买价（分）", example = "1500")
	public Integer price;

	@Schema(description = "限购数量（可 null）", example = "1")
	public Integer limit_num;

	@Schema(description = "下单数（缺省 0）", example = "0")
	public Integer order_num;

	@Schema(description = "助力规则（cutdown_rules 原样字符串，可 null）", example = "null")
	public String bargain_rules;

	@Schema(description = "砍价区间（JSON 解析：数组/非空对象；空/非法 → []）", example = "[]")
	public Object bargain_range;

	@Schema(description = "助力人数区间（JSON Map；空 → null；非法 → 422 数据解析失败）", example = "null")
	public Object people_range;

	@Schema(description = "底价（分，缺省 0）", example = "100")
	public Integer min_price;

	@Schema(description = "开始时间（Unix 秒，可 null）", example = "1765296000")
	public Long begin_time;

	@Schema(description = "结束时间（Unix 秒，可 null）", example = "1765555200")
	public Long end_time;

	@Schema(description = "分享文案（可 null）", example = "null")
	public String share_msg;

	@Schema(description = "助力图片数组（JSON 解析；空 → []；非法 → 422 数据解析失败）", example = "")
	public java.util.List<String> help_pics;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "是否已过期（end_time<now；end null → false）", example = "false")
	public Boolean is_expired;

	@Schema(description = "商品 ID（**字符串**，可 null）", example = "101")
	public String item_id;

}
