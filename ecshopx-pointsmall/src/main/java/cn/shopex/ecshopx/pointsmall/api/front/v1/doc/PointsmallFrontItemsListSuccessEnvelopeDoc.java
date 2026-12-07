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

package cn.shopex.ecshopx.pointsmall.api.front.v1.doc;

import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsListNormalRowDoc;
import cn.shopex.ecshopx.pointsmall.api.admin.v1.doc.PointsmallItemsListSkuRowDoc;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；点商城商品列表成功信封（标准 ApiResult，pointsmall front ItemsController.getItemsList →
 * goods PointsmallItemsFrontListServiceImpl.list）。
 * **data 键集**：total_count/list 恒有 + **cur 恒追加**（默认货币 6-7 键）+
 * 默认分支 **brand_list**（{total_count,list}，品牌行 6 键）+ **tdk_data 条件键**（is_tdk=1，{title,mate_description,mate_keywords}）。
 * **行双分支**：is_default=false → SKU 分支（allOf 后台 PointsmallItemsListSkuRow 基底；
 * **差异**：无 item_cat_id、无 itemMainCatName/itemCatName〔front 不做分类名富化〕，goods_store 字符串、item_spec 元素 8 键）；
 * 默认分支 → allOf 后台 PointsmallItemsListNormalRow 基底（**差异**：无 itemMainCatName/itemCatName；
 * goods_store 字符串追加）。两分支 itemName 覆写 + 多语言切片（item_name/brief/intro）。
 * **分类树空/交集空早退**：{total_count:0,list:[],cur[,tdk_data]}（无 brand_list）。
 * 排序 goodsSort：1 销量 DESC/2 积分 DESC/3 积分 ASC/4 新品 DESC/默认 sort DESC，再 item_id DESC。
 * 副作用：无（只读 SELECT）。
 */
@Schema(name = "PointsmallFrontItemsListSuccessEnvelope")
public class PointsmallFrontItemsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "商品分页（total_count/list/cur 恒有；brand_list 默认分支；tdk_data 条件）")
	public PointsmallFrontItemsListDataDoc data;

	@Schema(name = "PointsmallFrontItemsListData")
	public static class PointsmallFrontItemsListDataDoc {

		@Schema(description = "过滤后全量计数", example = "12")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(oneOf = {
					PointsmallFrontItemsNormalRowDoc.class,
					PointsmallFrontItemsSkuRowDoc.class
				}),
				arraySchema = @Schema(description = "商品行（默认分支 / is_default=false SKU 分支，双形态 oneOf）"))
		public List<Object> list;

		@Schema(description = "默认货币（恒追加）")
		public PointsmallFrontCurDoc cur;

		@Schema(description = "品牌筛选（**默认分支**；早退形态无此键）")
		public PointsmallFrontBrandListDoc brand_list;

		@Schema(description = "TDK 设置（**条件键**：is_tdk=1；title/mate_description/mate_keywords）", example = "{\"title\":\"\",\"mate_description\":\"\",\"mate_keywords\":\"\"}")
		public Object tdk_data;
	}

	/** 默认分支行：后台 66 键基底，front 无分类名富化。 */
	@Schema(
			name = "PointsmallFrontItemsNormalRow",
			allOf = {PointsmallItemsListNormalRowDoc.class},
			description = "默认分支行（基底 PointsmallItemsListNormalRow；**front 不输出 itemMainCatName/itemCatName**；"
					+ "另追加 goods_store 字符串〔主商品库存合计〕；itemName 覆写/多语言切片）")
	public static class PointsmallFrontItemsNormalRowDoc {

		@Schema(description = "主商品库存合计（**字符串**；front 追加）", example = "100")
		public String goods_store;
	}

	/** SKU 分支行：后台 69 键基底，front 无 item_cat_id/分类名。 */
	@Schema(
			name = "PointsmallFrontItemsSkuRow",
			allOf = {PointsmallItemsListSkuRowDoc.class},
			description = "SKU 分支行（is_default=false；基底 PointsmallItemsListSkuRow；**front 不输出 item_cat_id/"
					+ "itemMainCatName/itemCatName**；goods_store 字符串/item_spec 元素 8 键/item_spec_desc 逗号拼接）")
	public static class PointsmallFrontItemsSkuRowDoc {
	}

	/** 默认货币 6-7 键。证据：putDefaultCur。 */
	@Schema(name = "PointsmallFrontCur")
	public static class PointsmallFrontCurDoc {

		@Schema(description = "货币配置 ID（**字符串**；条件键：配置 id 非 null）", example = "1")
		public String id;

		@Schema(description = "公司 ID（字符串）", example = "38")
		public String company_id;

		@Schema(description = "货币代码", example = "CNY")
		public String currency;

		@Schema(description = "货币名称", example = "人民币")
		public String title;

		@Schema(description = "货币符号", example = "￥")
		public String symbol;

		@Schema(description = "汇率", example = "1.0")
		public Object rate;

		@Schema(description = "是否默认（布尔）", example = "true")
		public Boolean is_default;

		@Schema(description = "适用平台（条件键：配置非 null）", example = "")
		public Object use_platform;
	}

	/** 品牌筛选 {total_count,list}。证据：PointsmallFrontBrandListServiceImpl。 */
	@Schema(name = "PointsmallFrontBrandList")
	public static class PointsmallFrontBrandListDoc {

		@Schema(description = "品牌数", example = "3")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = PointsmallFrontBrandRowDoc.class),
				arraySchema = @Schema(description = "品牌行（6 键）"))
		public List<PointsmallFrontBrandRowDoc> list;
	}

	@Schema(name = "PointsmallFrontBrandRow")
	public static class PointsmallFrontBrandRowDoc {

		@Schema(description = "属性 ID（字符串；null → 空串）", example = "1")
		public String attribute_id;

		@Schema(description = "品牌名（null → 空串）", example = "示例品牌")
		public String attribute_name;

		@Schema(description = "排序", example = "0")
		public Integer attribute_sort;

		@Schema(description = "是否展示（域原样；null → 空串）", example = "true")
		public Object is_show;

		@Schema(description = "是否图片（域原样；null → 空串）", example = "true")
		public Object is_image;

		@Schema(description = "品牌图（null → 空串）", example = "")
		public String image_url;
	}
}