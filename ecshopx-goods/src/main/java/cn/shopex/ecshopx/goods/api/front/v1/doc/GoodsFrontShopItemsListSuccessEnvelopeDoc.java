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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；小店商品列表成功信封（标准 ApiResult）。WxappShopItemsListServiceImpl.execute：
 * 推广范围 user=shop_user_id（Long 非法→0）否则登录会员；goodsMode=all 全部否则 select rebate=1；推广 JOIN 计数 0/goods 集空 → **早退 {total_count:0,list:[]}（无附加键）**。
 * 恒 is_default=true/approve_status=onsale,only_show；keywords 同时写 item_name+keywords；category_id 树展开 item_id；page/pageSize 宽松（缺省 1/20，非法归一，**无 422 校验**）。
 * 富化：会员价+促销标签+无活动标签去 activity_price+store 三级回填；**无 cur/newFilter/tdk_data/cart_num/is_fav/跨境税**。只读。
 */
@Schema(name = "GoodsFrontShopItemsListSuccessEnvelope")
public class GoodsFrontShopItemsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "小店列表 data")
	public GoodsFrontShopItemsListData data;

	@Schema(name = "GoodsFrontShopItemsListData", description = "小店商品列表 data")
	public static class GoodsFrontShopItemsListData {

		@Schema(description = "命中总数（默认 SKU 维度 COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "商品行（复用 GoodsFrontItemsListRow 键集；无 cart_num/is_fav/跨境税/logistics_store/type 字符串化富化；store 三级回填：行 store>0 保留 → 店铺行 store → 平台在售 SKU store）")
		public java.util.List<GoodsFrontItemsListRowDoc> list;

		@Schema(description = "SPU 总数镜像（=total_count；**仅非早退路径**）", example = "1")
		public Long goods_total;

		@Schema(description = "品牌聚合（仅非早退路径）")
		public GoodsFrontItemsListSuccessEnvelopeDoc.GoodsFrontBrandList brand_list;

		@Schema(description = "本页命中前台标签（仅非早退路径；12 键行）")
		public java.util.List<GoodsFrontSelectTagRowDoc> select_tags_list;

		@Schema(description = "导购门店空态标记（条件：salesman gate 判空；此时仅 total_count/list/nosalestore）", example = "1")
		public Integer nosalestore;
	}
}
