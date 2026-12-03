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
 * 仅 OpenAPI 文档；更新助力请求体（BargainPromotionsController.updateBargain，@FlexibleBody Map required=true，
 * 空 body → 422「请求体不能为空」）。**query 首个非空白值先取，body 同名键覆盖**；
 * bargain_id 恒取路径值（body/query 同名键被覆盖）、company_id 由 JWT 强制覆盖。
 * 校验链（BargainPromotionCreateService.updateBargain，文案本地化）：bargain_id 必填 ≥0 →
 * 12 项参数校验（title/ad_pic/item_name/item_pics/bargain_rules/share_msg 必填 trim；price/mkt_price 正小数（元）；
 * limit_num 正整数；people_range 对象{min,max} 必填；help_pics 非空数组；item_id 必填数字）→
 * begin_time/end_time 必填（秒/毫秒/yyyy-MM-dd；begin<end）→ 元转分（DOWN 截断）→ min_price>0 且 ≤price 且 <mkt_price →
 * mkt_price-price ≥1 元 → min≥1、max≥1、max>min → 跨促销冲突 guard → 赠品 SKU 拒绝 →
 * **有用户发起 → 422「助力活动已经有用户发起，不能编辑！」** → 查无 → 422 → **已结束 → 422「助力活动已经结束，不能编辑！」**。
 * 注意：cutdown_range/order_num/created 保留原值（请求不读取）；**无 @Transactional**。
 */
@Schema(name = "PromotionsBargainUpdateBody")
public class PromotionsBargainUpdateBodyDoc {

	@Schema(description = "活动名称（**必填非空白 trim**，否则 422「活动名称必填」）", example = "砍价购")
	public String title;

	@Schema(description = "活动图片（**必填**「活动图片必填」）", example = "https://example.com/ad.png")
	public String ad_pic;

	@Schema(description = "商品名称（**必填**「商品名称必填」）", example = "示例商品")
	public String item_name;

	@Schema(description = "商品图片（**必填**「商品图片必填」）", example = "https://example.com/item.png")
	public String item_pics;

	@Schema(description = "商品 SKU ID（**必填数字**；缺失「商品id必填」，非数字「商品id格式不正确」；赠品 SKU → 422「该商品为赠品，请检查后再提交！」）", example = "101")
	public Object item_id;

	@Schema(description = "商品简介（可选；trim 空 → null）", example = "")
	public String item_intro;

	@Schema(description = "购买价（**元**，正小数；非法/≤0 → 422「商品价格必填,且要大于0」；存分 DOWN 截断）", example = "15.00")
	public Object price;

	@Schema(description = "原价（**元**，正小数；422「商品折扣额必填,且要大于0」；**mkt_price-price 差须 ≥1 元**否则 422「原价和底价之间的差价要大于￥1」）", example = "20.00")
	public Object mkt_price;

	@Schema(description = "底价（**元**，>0 且 ≤price 且 <mkt_price；422「底价必填,且要大于0」/「底价不能高于购买价格」/「底价必须低于原价」）", example = "1.00")
	public Object min_price;

	@Schema(description = "限购数量（**正整数**，否则 422「限制购买数量必填,且要大于0」）", example = "1")
	public Object limit_num;

	@Schema(description = "助力规则（**必填**「助力规则必填」；原样字符串存储）", example = "每人砍一刀")
	public String bargain_rules;

	@Schema(description = "助力人数区间（**必填对象 {min,max}**；min≥1「最少助力人数必填」、max≥1「最多助力人数必须大于0且必填」、max>min「最多助力人数要大于最少助力人数」；归一 {min,max} JSON 存储）", example = "{\"min\":2,\"max\":5}")
	public Object people_range;

	@Schema(description = "分享内容（**必填**「分享内容必填」）", example = "快来帮我砍价")
	public String share_msg;

	@Schema(description = "翻牌图片数组（**必填非空 Collection**，否则 422「翻牌图片必填」；元素 String 化 JSON 存储）", example = "[\"https://example.com/flip.png\"]")
	public Object help_pics;

	@Schema(description = "开始时间（**必填**「助力开始时间必填」；Unix 秒/毫秒（≥1e12 除 1000）/yyyy-MM-dd；Boolean/Map/数组「活动时间格式不正确」）", example = "2026-12-10")
	public Object begin_time;

	@Schema(description = "结束时间（**必填**「助力结束时间必填」；须 >begin「结束时间要大于开始时间」）", example = "2026-12-13")
	public Object end_time;

	@Schema(description = "国家码（多语言 langTag，非空白优先，缺省请求语言/zh-CN）", example = "CN")
	public String country_code;

}
