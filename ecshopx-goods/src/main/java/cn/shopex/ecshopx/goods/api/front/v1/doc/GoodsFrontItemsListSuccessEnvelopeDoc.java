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
 * 仅 OpenAPI 文档；wxapp 商品列表成功信封（标准 ApiResult）。WxappGoodsItemsListServiceImpl.execute：
 * 恒 total_count/list/cur；默认模式（is_default 缺省 true）附 newFilter/brand_list/select_tags_list；导购 gate 判空附 nosalestore；is_tdk=1 附 tdk_data。
 * 空态三源：promoter_shop 无在售/解析失败、salesman gate、ES 失败且禁回落 → {total_count:0,list:[]}（+cur 及默认模式附加键）。
 * 副作用：cur 缺省自动插 CNY 货币行；其余只读（ES/DB 查询、Redis 推广配置/TDK）。
 */
@Schema(name = "GoodsFrontItemsListSuccessEnvelope")
public class GoodsFrontItemsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表 data（total_count/list/cur 恒在 + 条件键）")
	public GoodsFrontItemsListData data;

	@Schema(name = "GoodsFrontItemsListData", description = "商品列表 data")
	public static class GoodsFrontItemsListData {

		@Schema(description = "命中总数（COUNT）", example = "1")
		public Long total_count;

		@Schema(description = "商品行列表（allOf 基础行+前台富化，见 GoodsFrontItemsListRow；无命中 []）")
		public java.util.List<GoodsFrontItemsListRowDoc> list;

		@Schema(description = "默认货币（恒在；7 固定键+条件 id/use_platform）")
		public GoodsFrontListCurDoc cur;

		@Schema(description = "导购门店空态标记（**条件**：salesman gate 判空时非 null 才输出）", example = "1")
		public Integer nosalestore;

		@Schema(description = "筛选回显（**仅默认模式**：26 白名单列键动态子集 + distributor_id 恒在；item_id 与 keywords 并存时去 keywords）",
				example = "{\"distributor_id\":[0],\"approve_status\":[\"onsale\",\"only_show\"],\"audit_status\":\"approved\"}")
		public java.util.Map<String, Object> newFilter;

		@Schema(description = "品牌聚合（**仅默认模式**）")
		public GoodsFrontBrandList brand_list;

		@Schema(description = "本页命中前台标签（**仅默认模式**；12 键行去重；无 → []）")
		public java.util.List<GoodsFrontSelectTagRowDoc> select_tags_list;

		@Schema(description = "TDK（**仅 is_tdk=1**：Redis TdkGiven_list 语种切片；缺失 → title/mate_description/mate_keywords 三空串键）",
				example = "{\"title\":\"\",\"mate_description\":\"\",\"mate_keywords\":\"\"}")
		public java.util.Map<String, Object> tdk_data;
	}

	@Schema(name = "GoodsFrontBrandList", description = "品牌聚合（total_count/list）")
	public static class GoodsFrontBrandList {

		@Schema(description = "品牌数", example = "1")
		public Long total_count;

		@Schema(description = "品牌行（6 键；无 → []）")
		public java.util.List<GoodsFrontBrandRowDoc> list;
	}
}
