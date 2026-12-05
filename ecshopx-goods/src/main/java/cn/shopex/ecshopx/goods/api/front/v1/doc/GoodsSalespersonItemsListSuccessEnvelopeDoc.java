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
 * 仅 OpenAPI 文档；导购商品列表成功信封（标准 ApiResult）。SalespersonItemsListServiceImpl.execute：
 * **data 双形态**：正常列表对象 / 店铺校验失败（distributor_id 首 id>0 且 is_valid≠true 或不存在）→ **data=[]（顶层空数组）**。
 * 区别 /goods/items：keywords→item_name（无标签/货号召回）、item_type 缺省 normal、恒排除跨境 type、无 ES 路径、无 promoter_shop/is_promoter/价格区间/brand_id/item_id 等参数、newFilter/brand_list/select_tags_list 恒在、cur.rate Double 原样。
 * category_id 树空/交集空 → {list:[],total_count:0}（仍附附加键）。类级 @QywxSalespersonAuth（企微导购会话）。副作用：cur 缺省插 CNY 行；其余只读。
 */
@Schema(name = "GoodsSalespersonItemsListSuccessEnvelope")
public class GoodsSalespersonItemsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "双形态：列表对象（total_count/list/newFilter/brand_list/select_tags_list/cur + 条件 nosalestore/tdk_data）或 **顶层空数组 []**（distributor_id 首个 id>0 但店铺无效/不存在）",
			oneOf = {GoodsSalespersonItemsListDataDoc.class})
	public Object data;

	@Schema(name = "GoodsSalespersonItemsListData", description = "导购商品列表 data")
	public static class GoodsSalespersonItemsListDataDoc {

		@Schema(description = "命中总数", example = "1")
		public Long total_count;

		@Schema(description = "商品行（复用 GoodsFrontItemsListRow 键集；导购路径排除跨境 type；无 promoter 三键/is_promoter 语义）")
		public java.util.List<GoodsFrontItemsListRowDoc> list;

		@Schema(description = "筛选回显（**恒在**，区别 /goods/items 仅默认模式；26 列白名单+distributor_id 字符串数组恒在）",
				example = "{\"distributor_id\":[\"0\"],\"approve_status\":[\"onsale\",\"only_show\"]}")
		public java.util.Map<String, Object> newFilter;

		@Schema(description = "品牌聚合（**恒在**）")
		public GoodsFrontItemsListSuccessEnvelopeDoc.GoodsFrontBrandList brand_list;

		@Schema(description = "本页命中前台标签（**恒在**；12 键行）")
		public java.util.List<GoodsFrontSelectTagRowDoc> select_tags_list;

		@Schema(description = "默认货币（恒在；rate Double 原样）")
		public GoodsSalespersonListCurDoc cur;

		@Schema(description = "导购门店空态标记（条件：salesman gate 判空非 null 才输出）", example = "1")
		public Integer nosalestore;

		@Schema(description = "TDK（**仅 is_tdk=1**）", example = "{\"title\":\"\",\"mate_description\":\"\",\"mate_keywords\":\"\"}")
		public java.util.Map<String, Object> tdk_data;
	}
}
