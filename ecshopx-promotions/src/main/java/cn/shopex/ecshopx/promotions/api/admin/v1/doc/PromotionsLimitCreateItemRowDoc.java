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
 * 仅 OpenAPI 文档；创建限购返回 items 行（LimitPromotionPersistenceDelegate.itemRowToMap，恒 14 键）。
 * **limit_id/distributor_id/item_id/company_id 经 wireBigint 字符串化**。类型证据 LimitItemPromotions 域。
 * goods：SKU 目录命中行逐条 INSERT（同时段重叠 → 422「商品已在限购{名称}」）；category/tag/brand：逐 ID INSERT（item_name/pics/spec=""、price=0）；
 * goods_import/其他：items 恒 []。
 */
@Schema(name = "PromotionsLimitCreateItemRow")
public class PromotionsLimitCreateItemRowDoc {

	@Schema(description = "限购活动 ID（**字符串化 bigint**）", example = "1")
	public String limit_id;

	@Schema(description = "店铺 ID（**字符串**；平台行恒 \"0\"）", example = "0")
	public String distributor_id;

	@Schema(description = "商品/类目/标签/品牌 ID（**字符串**）", example = "101")
	public String item_id;

	@Schema(description = "行类型（normal 实体 / service 服务 / category 主类目 / tag 标签 / brand 品牌；空白 → normal）", example = "normal")
	public String item_type;

	@Schema(description = "限购数量（=请求 limit）", example = "2")
	public Long limit_num;

	@Schema(description = "公司 ID（**字符串**）", example = "1")
	public String company_id;

	@Schema(description = "商品名（goods 来自 SKU 目录；category/tag/brand 行恒 \"\"）", example = "口罩")
	public String item_name;

	@Schema(description = "商品图（goods 取目录 pics[0]；其余 \"\"）", example = "https://cdn.example.com/item.jpg")
	public String pics;

	@Schema(description = "商品原价（分；goods 来自目录；其余 0）", example = "10000")
	public Integer price;

	@Schema(description = "规格描述（goods 来自目录；其余 \"\"）", example = "红色 L")
	public String item_spec_desc;

	@Schema(description = "起始时间（Unix 秒，=活动）", example = "1765296000")
	public Integer start_time;

	@Schema(description = "截止时间（Unix 秒，=活动）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;
}
