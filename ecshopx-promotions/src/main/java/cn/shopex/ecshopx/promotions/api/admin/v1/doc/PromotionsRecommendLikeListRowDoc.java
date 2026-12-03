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
 * 仅 OpenAPI 文档；猜你喜欢列表行（SQL 16 固定列 + NULL 补键 + RecommendLikeAdminListRowEnrichmentPortImpl.enrichRows 增强）。
 * 16 SQL 固定列（NULL 补键）+ promotion_activity/cross_border_tax/cross_border_tax_rate 恒写（goods_id>0 时）
 * + 条件 member_grade_name/member_price/activity_price + **动态 {lv_type}_price 键**。证据见各字段说明。
 */
@Schema(name = "PromotionsRecommendLikeListRow")
public class PromotionsRecommendLikeListRowDoc {

	@Schema(description = "店铺 ID（standard+distributor_id≠0 → d_items 值；否则 items.distributor_id；JDBC NULL → null）", example = "0")
	public Long distributor_id;

	@Schema(description = "售价（分；同分支来源；**跨境行被覆写为含税价**）", example = "10000")
	public Long price;

	@Schema(description = "库存（同分支来源）", example = "100")
	public Long store;

	@Schema(description = "公司 ID（r_items）", example = "1")
	public Long company_id;

	@Schema(description = "猜你喜欢记录 ID（r_items.id）", example = "1")
	public Long id;

	@Schema(description = "排序（r_items.sort）", example = "0")
	public Integer sort;

	@Schema(description = "SKU ID（items LEFT JOIN；无商品 null）", example = "101")
	public Long item_id;

	@Schema(description = "货品 ID", example = "11")
	public Long goods_id;

	@Schema(description = "商品名（多语言 item_name 非空覆盖）", example = "口罩")
	public String item_name;

	@Schema(description = "=item_name（增强后回填；null → \"\"）", example = "口罩")
	public String itemName;

	@Schema(description = "商品简介（多语言 brief 非空覆盖；可 null）", example = "一次性口罩")
	public String brief;

	@Schema(description = "市场价（分；可 null）", example = "12000")
	public Long market_price;

	@Schema(description = "规格标记（items.nospec；可 null）", example = "true")
	public Object nospec;

	@Schema(description = "商品类型（**增强后转字符串**；join 缺失保持 null）", example = "1")
	public String type;

	@Schema(description = "上架状态（onsale 等；可 null）", example = "onsale")
	public String approve_status;

	@Schema(description = "商品图（**DB JSON 解析**；null/空白/非法 → null）")
	public Object pics;

	@Schema(description = "【条件键：访客默认会员等级查有】等级展示名", example = "普通会员")
	public String member_grade_name;

	@Schema(description = "【条件键：等级定制价>0 或折扣 0-99】会员价（分；**跨境行被覆写为含税价**）", example = "9500")
	public Integer member_price;

	@Schema(description = "【goods_id>0 时恒写】命中的促销标签数组（时间窗内 is_all_items=1 或 goods 命中；店铺范围过滤；activity_price DESC；无命中 []）")
	public java.util.List<PromotionsRecommendLikePromotionTagDoc> promotion_activity;

	@Schema(description = "【条件键：命中活动价类标签】活动价（分；**跨境行被覆写为含税价并同步 promotion_activity 末元素**）", example = "9000")
	public Long activity_price;

	@Schema(description = "跨境税（分；非跨境恒 0；跨境=税基×税率% DOWN）", example = "0")
	public Long cross_border_tax;

	@Schema(description = "跨境税率（百分数 BigDecimal；非跨境恒 0）", example = "0")
	public Object cross_border_tax_rate;

	@Schema(description = "【动态键：{lv_type}_price（如 vip_price/svip_price），仅对应 VIP 等级定制价>0 或折扣 0-99 时写入】该等级会员价（分）。"
			+ "键集由本公司 VIP 等级 lv_type 运行时决定（WxappGoodsItemsListMemberPriceApplyService），样例见 operation example")
	public Object vip_price;
}
