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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；商品推荐规则详情成功信封（标准 ApiResult，GoodsRecommendRuleAdminController.getRule）。
 * 证据：{@code GoodsRecommendRuleAdminService.getRuleDetail}——data 恒 11 键：
 * id/rule_name/created/main_total/recommend_total/main_page/main_page_size/recommend_page/recommend_page_size/main_items/recommend_items；
 * 分页：page&lt;1 → 1；pageSize≤0 → 20，上限 100；主商品关联按 id 升序，推荐商品关联按 sort+id 升序；
 * 行视图 toItemView：goods_id/item_id（展示商品按 goods_id 解析，缺失 null）+ 条件键 item_name/price/pics/distributor_id/approve_status（展示商品存在时）。只读，无写库。
 */
@Schema(name = "GoodsRecommendRuleDetailSuccessEnvelope")
public class GoodsRecommendRuleDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "规则详情（恒 11 键）")
	public GoodsRecommendRuleDetailDataDoc data;

	@Schema(name = "GoodsRecommendRuleDetailData")
	public static class GoodsRecommendRuleDetailDataDoc {

		@Schema(description = "规则 ID", example = "1")
		public Long id;

		@Schema(description = "规则名称", example = "口罩搭配推荐")
		public String rule_name;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "主商品关联总数", example = "1")
		public Long main_total;

		@Schema(description = "推荐商品关联总数", example = "2")
		public Long recommend_total;

		@Schema(description = "主商品页码（<1 回落 1）", example = "1")
		public Integer main_page;

		@Schema(description = "主商品每页条数（≤0 回落 20，上限 100）", example = "20")
		public Integer main_page_size;

		@Schema(description = "推荐商品页码（<1 回落 1）", example = "1")
		public Integer recommend_page;

		@Schema(description = "推荐商品每页条数（≤0 回落 20，上限 100）", example = "20")
		public Integer recommend_page_size;

		@Schema(description = "主商品行（关联 id 升序；视图见 GoodsRecommendRuleItemView）")
		public List<GoodsRecommendRuleItemViewDoc> main_items;

		@Schema(description = "推荐商品行（关联 sort+id 升序；视图见 GoodsRecommendRuleItemView）")
		public List<GoodsRecommendRuleItemViewDoc> recommend_items;
	}

	@Schema(name = "GoodsRecommendRuleItemView", description = "规则商品行视图（toItemView；展示商品缺失时仅 goods_id/item_id=null）")
	public static class GoodsRecommendRuleItemViewDoc {

		@Schema(description = "产品 SPU ID（关联键）", example = "11")
		public Long goods_id;

		@Schema(description = "展示商品 SKU ID（按 goods_id 解析；缺失 null）", example = "101", nullable = true)
		public Long item_id;

		@Schema(description = "商品名称（**条件键**：展示商品存在时）", example = "口罩")
		public String item_name;

		@Schema(description = "销售价（单位分；**条件键**：展示商品存在时）", example = "10000")
		public Long price;

		@Schema(description = "图片（items.pics 原始 JSON 串；**条件键**：展示商品存在时）", example = "[]")
		public String pics;

		@Schema(description = "店铺 ID（**条件键**：展示商品存在时）", example = "0")
		public Long distributor_id;

		@Schema(description = "商品状态（**条件键**：展示商品存在时；onsale/offline_sale/instock/only_show）", example = "onsale")
		public String approve_status;
	}
}