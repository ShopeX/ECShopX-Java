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
 * 仅 OpenAPI 文档；限购详情行（LimitPromotionsInfoService.info，恒 26 键）。
 * 基础 19 键同创建返回（id 字符串化、valid_grade/tag_ids/brand_ids 已解析数组、rule JSON 串、error_desc 原文），
 * 但 **start_time/end_time 被覆盖为 yyyy-MM-dd HH:mm:ss 字符串（固定 Asia/Shanghai）**；
 * 另 7 键：items/itemTreeLists（复用 marketing SKU 行）+ rel_category_ids/item_category + rel_tag_ids/tag_list + rel_brand_ids/brand_list。
 * limit_name 多语言非空覆盖。查无 → 422「未查询到更新数据」。
 */
@Schema(name = "PromotionsLimitInfoRow")
public class PromotionsLimitInfoRowDoc {

	@Schema(description = "限购活动 ID（**字符串化 bigint**）", example = "1")
	public String limit_id;

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String company_id;

	@Schema(description = "活动名称（多语言 limit_name 非空覆盖）", example = "双12限购")
	public String limit_name;

	@Schema(description = "限购类型（global/shop；可 null）", example = "global")
	public String limit_type;

	@Schema(description = "限购商品总数", example = "10")
	public Integer total_item_num;

	@Schema(description = "已导入商品数", example = "8")
	public Integer valid_item_num;

	@Schema(description = "导入错误描述（**原文**，空白 → null；与列表摘要不同）", example = "第2行错误, 无法识别的店铺码：S009")
	public String error_desc;

	@Schema(description = "适用会员等级（**已解析数组**，逗号串 split；空 []）")
	public java.util.List<String> valid_grade;

	@Schema(description = "限购规则（**DB JSON 字符串** {day,limit}，未解析）", example = "{\"day\":1,\"limit\":2}")
	public String rule;

	@Schema(description = "开始时间（**yyyy-MM-dd HH:mm:ss 字符串，固定 Asia/Shanghai**；epoch 值被覆盖；null → 0 epoch 格式化）", example = "2026-12-10 00:00:00")
	public String start_time;

	@Schema(description = "结束时间（**yyyy-MM-dd HH:mm:ss 字符串，固定 Asia/Shanghai**）", example = "2026-12-13 00:00:00")
	public String end_time;

	@Schema(description = "适用范围数值（1 商品 / 2 分类 / 3 标签 / 4 品牌）", example = "1")
	public Integer use_bound;

	@Schema(description = "标签 ID（**已解析数组**；null/非法 JSON → []）")
	public java.util.List<Object> tag_ids;

	@Schema(description = "品牌 ID（**已解析数组**；空 []）")
	public java.util.List<Object> brand_ids;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

	@Schema(description = "添加者类型（admin/staff/distributor；可 null）", example = "admin")
	public String source_type;

	@Schema(description = "添加者 ID（**字符串**；null → null）", example = "0")
	public String source_id;

	@Schema(description = "平台限购 SKU 行（promotions_limit_item item_type=normal 且 distributor_id=0，created DESC **LIMIT 1000** → loadSkuItemsListForMarketingGift 去富化 SKU 行，按请求 item_id 序；查无 []；复用 PromotionsMarketingInfoSkuRow）")
	public java.util.List<PromotionsMarketingInfoSkuRowDoc> items;

	@Schema(description = "多规格树（命中 SKU 行按 rel created DESC 序 → MultiSpecItemsTreeFormatter 按 default_item_id 合并，多规格嵌套 spec_items；无 []）")
	public java.util.List<PromotionsMarketingInfoSkuRowDoc> itemTreeLists;

	@Schema(description = "关联分类 ID（limit_category 行 category_level null/0；无 []）")
	public java.util.List<Long> rel_category_ids;

	@Schema(description = "主类目 ID（limit_category 行 category_level>0；无 []）")
	public java.util.List<Long> item_category;

	@Schema(description = "=tag_ids（同值别名）")
	public java.util.List<Object> rel_tag_ids;

	@Schema(description = "标签详情数组（itemsTagToRow 恒 13 键；复用 PromotionsMarketingInfoTag）")
	public java.util.List<PromotionsMarketingInfoTagDoc> tag_list;

	@Schema(description = "=brand_ids（同值别名）")
	public java.util.List<Object> rel_brand_ids;

	@Schema(description = "品牌详情数组（itemsAttributeToRow 恒 7 键；复用 PromotionsMarketingInfoBrand）")
	public java.util.List<PromotionsMarketingInfoBrandDoc> brand_list;
}
