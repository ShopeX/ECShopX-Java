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
 * 仅 OpenAPI 文档；管理端商品详情行（allOf 基础行 GoodsItemsListRow + 详情专属覆盖/新增键）。
 * 证据：{@code PlatformItemsDetailCoreService.build/finishCommonEnrichments/applyItemSpecBlock/applyCategoryAndPaths}、
 * {@code GoodsItemsDetailFacadeService.buildDetailPayload}（tagList/item_params_list/intro JSON 化）、
 * {@code ItemsDetailAttributeIdsEnricher}（item_params_list/item_spec_list）、{@code ItemsDetailSpecDisplayService}（custom_spec_id/name）、
 * {@code DistributorItemsDetailMergeService}（standard 店铺合并）。
 * 注意：详情中 item_category 覆盖为销售分类 ID 数组（基础行为主类目串）；intro 可能为 JSON 对象/数组（parseIntroJsonIfNeeded）。
 */
@Schema(name = "GoodsItemsDetailRow", allOf = {GoodsItemsListRowDoc.class})
public class GoodsItemsDetailRowDoc {

	@Schema(description = "数据来源（supplier_goods 供应商货源；缺省 \"\"）", example = "")
	public String data_source;

	@Schema(description = "销售分类 ID 数组（**详情覆盖**：items_rel_cats；基础行 item_category 为主类目串）", example = "[10]")
	public List<Long> item_category;

	@Schema(description = "主类目路径（数组；无则 []）")
	public List<Object> item_category_main;

	@Schema(description = "分类路径信息（数组；getCategoryPathById；无则 []）")
	public List<Object> item_category_info;

	@Schema(description = "多规格 SKU 行（单规格/services 恒 []；行键见 GoodsItemsDetailSpecRow）")
	public List<GoodsItemsDetailSpecRowDoc> spec_items;

	@Schema(description = "规格图（主商品 item_spec 关系图 URL；缺省 \"\"）", example = "")
	public String spec_pics;

	@Schema(description = "属性 ID 列表（品牌/参数/规格关联）")
	public List<Long> attribute_ids;

	@Schema(description = "自定义属性值（attribute_id → 值 映射对象）")
	public Object attr_values_custom;

	@Schema(description = "商品参数行（{attribute_name,attribute_value_name} 等；无则回退默认参数）")
	public List<Object> item_params;

	@Schema(description = "规格描述（item_spec_desc 数组，spec_id 倒序）")
	public List<Object> item_spec_desc;

	@Schema(description = "规格图列表（spec_images）")
	public List<Object> spec_images;

	@Schema(description = "图文详情（已处理 data-image；可能为 JSON 对象/数组或字符串）")
	public Object intro;

	@Schema(description = "视频 URL（非 tencent 且有 videos 时解析；否则 \"\"）", example = "")
	public String videos_url;

	@Schema(description = "腾讯视频 VID（**条件键**：video_type=tencent 时出现，值同 videos）", example = "")
	public String tencent_vid;

	@Schema(description = "店铺可售状态（instock/only_show → false，否则 true；standard 合并取平台模式）", example = "true")
	public Boolean distributor_sale_status;

	@Schema(description = "总库存（多规格汇总；单规格取 store）", example = "100")
	public Integer item_total_store;

	@Schema(description = "总销量（多规格汇总；单规格取 sales）", example = "0")
	public Integer item_total_sales;

	@Schema(description = "店铺信息（distributor_info 加载对象）")
	public Object distributor_info;

	@Schema(description = "产地国名称（缺省 \"\"）", example = "")
	public String origincountry_name;

	@Schema(description = "产地国图片 URL（缺省 \"\"）", example = "")
	public String origincountry_img_url;

	@Schema(description = "运费模板名称（缺省 \"\"）", example = "")
	public String templates_name;

	@Schema(description = "商品状态（多规格按 SKU 聚合 approve_status）", example = "onsale")
	public String approve_status;

	@Schema(description = "积分（**条件键**：单规格非订单积分时 point_num）", example = "0")
	public Integer point_num;

	@Schema(description = "商品标签列表（platform 路径 enrich；结构同列表 tagList）")
	public List<GoodsItemsAdminListRowDoc.GoodsItemsTagDoc> tagList;

	@Schema(description = "商品参数列表（attribute_ids 富化 / supplier 路径缺省 []）")
	public List<Object> item_params_list;

	@Schema(description = "商品规格列表（**条件键**：attribute_ids 富化含规格时出现）")
	public List<Object> item_spec_list;

	@Schema(description = "商品描述列表（platform 自营详情恒在；goods_ext_config.item_descriptions，未配置为 []）")
	public List<GoodsItemsCreateBodyDoc.GoodsItemsDescriptionRowDoc> item_descriptions;

	@Schema(description = "分享图 URL（platform 自营详情恒在；未配置为 \"\"）", example = "https://img/share.jpg")
	public String share_pic;

	@Schema(description = "分享标题（platform 自营详情恒在；未配置为 \"\"）", example = "OpenMove 骨传导运动耳机")
	public String share_title;

	@Schema(description = "分享描述（platform 自营详情恒在；未配置为 \"\"）", example = "轻量舒适，开放双耳")
	public String share_desc;

	@Schema(description = "商品描述列表（platform 自营详情恒在；goods_ext_config.item_descriptions，未配置为 []）")
	public List<GoodsItemsCreateBodyDoc.GoodsItemsDescriptionRowDoc> item_descriptions;

	@Schema(description = "分享图 URL（platform 自营详情恒在；未配置为 \"\"）", example = "https://img/share.jpg")
	public String share_pic;

	@Schema(description = "分享标题（platform 自营详情恒在；未配置为 \"\"）", example = "OpenMove 骨传导运动耳机")
	public String share_title;

	@Schema(description = "分享描述（platform 自营详情恒在；未配置为 \"\"）", example = "轻量舒适，开放双耳")
	public String share_desc;

	@Schema(name = "GoodsItemsDetailSpecRow", description = "详情多规格 SKU 行")
	public static class GoodsItemsDetailSpecRowDoc {

		@Schema(description = "SKU 商品 ID", example = "102")
		public Long item_id;

		@Schema(description = "销售价（单位分）", example = "10000")
		public Integer price;

		@Schema(description = "库存", example = "10")
		public Integer store;

		@Schema(description = "成本价（单位分）", example = "5000")
		public Integer cost_price;

		@Schema(description = "货号", example = "")
		public String item_bn;

		@Schema(description = "条形码", example = "")
		public String barcode;

		@Schema(description = "原价（单位分）", example = "12000")
		public Integer market_price;

		@Schema(description = "计量单位", example = "件")
		public String item_unit;

		@Schema(description = "体积", example = "0")
		public Double volume;

		@Schema(description = "上架状态", example = "onsale")
		public String approve_status;

		@Schema(description = "是否默认", example = "true")
		public Boolean is_default;

		@Schema(description = "重量（十进制字符串）", example = "0")
		public String weight;

		@Schema(description = "规格值列表（{spec_id,spec_value_id,spec_value_name}，spec_id 倒序）")
		public List<Object> item_spec;

		@Schema(description = "自定义规格 ID（spec_value_id 以 - 连接）", example = "1-2")
		public String custom_spec_id;

		@Schema(description = "自定义规格名（spec_value_name 以 、 连接）", example = "红色、XL")
		public String custom_spec_name;

		@Schema(description = "积分", example = "0")
		public Integer point_num;

		@Schema(description = "起订量", example = "0")
		public Integer start_num;

		@Schema(description = "发货时间（天）", example = "0")
		public Integer delivery_time;
	}
}