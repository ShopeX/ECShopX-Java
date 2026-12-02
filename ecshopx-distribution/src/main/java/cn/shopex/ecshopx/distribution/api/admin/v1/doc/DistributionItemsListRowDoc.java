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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；店铺关联商品列表行。基础键来自 {@code GoodsItemsListRowMapper.toRow}（95 键 + 5 camelCase 镜像），
 * 经 {@code DistributorItemsRelListCoreService.query}（v_store/origincountry_name/origincountry_img_url、多语言覆盖 item_name/brief/intro、
 * dealListStore 汇总 store）与 {@code DistributorItemsListOrchestratorImpl.enrichRows}（tagList/item_holder/supplier_name/gross_profit_rate/is_default(0/1)/itemMainCatName/itemCatName/distributor_name）及
 * {@code GoodsItemsListPresaleMarkerEnricher.enrichListRows}（is_presale/presale_type/presale_status，与 {@code GET /goods/items} 列表一致）增补。
 * 条件键：standard 模式 {@code DistributorItemsListSkuSpecApplier} 增补 item_spec/item_spec_desc；platform 模式 {@code ItemsMedicineService} 增补 17 药品键、
 * {@code ItemsSkuListAssembler.applyTypeLabels} 填充 type_labels。类型证据：goods {@code Items}/{@code ItemsMedicine} 域 + 上述映射/增补服务。
 */
@Schema(name = "DistributionItemsListRow", description = "店铺关联商品行（基础 106 键 + 条件 SKU/药品键）")
public class DistributionItemsListRowDoc {

	@Schema(description = "商品（SKU）ID", example = "1")
	public Long item_id;

	@Schema(description = "货品（SPU）ID", example = "1")
	public Long goods_id;

	@Schema(description = "是否预售 SPU（goods_presale_config 有效配置）", example = "false")
	public Boolean is_presale;

	@Schema(description = "预售类型（仅 is_presale=true）", example = "deposit")
	public String presale_type;

	@Schema(
			description = "预售阶段（仅 is_presale=true；订金/全款窗口）",
			example = "in_progress",
			allowableValues = {"not_started", "in_progress", "ended"})
	public String presale_status;

	@Schema(description = "商品名称（多语言可覆盖）", nullable = true, example = "商品A")
	public String item_name;

	@Schema(description = "售价（分）", nullable = true, example = "100")
	public Long price;

	@Schema(description = "库存（按 SPU 汇总）", nullable = true, example = "10")
	public Long store;

	@Schema(description = "无规格（Boolean）", example = "true")
	public Boolean nospec;

	@Schema(description = "商品类目（字符串）", nullable = true)
	public String item_category;

	@Schema(description = "主类目 ID（item_category 解析，Long 或字符串）")
	public Object item_main_cat_id;

	@Schema(description = "销售类目 ID 列表（fillSaleCategoryIds 回填）")
	public List<Long> item_cat_id;

	@Schema(description = "商品类型（缺省 services）", example = "normal")
	public String item_type;

	@Schema(description = "消费类型（缺省 every）", example = "every")
	public String consume_type;

	@Schema(description = "商品图片（解析后列表）")
	public Object pics;

	@Schema(description = "其他产品素材（解析后）")
	public Object other_product_materials;

	@Schema(description = "类型标签（platform 模式填充，11 键对象数组；缺省 []）")
	public List<DistributionItemsListTypeLabelDoc> type_labels;

	@Schema(description = "品牌 logo（可被品牌属性覆盖）", nullable = true)
	public String brand_logo;

	@Schema(description = "品牌名称（可被品牌属性覆盖）", nullable = true)
	public String goods_brand;

	@Schema(description = "促销活动（缺省 []）")
	public Object promotion_activity;

	@Schema(description = "活动价（缺省 null）", nullable = true)
	public Object activity_price;

	@Schema(description = "商品标签（12 键对象数组；无则 []）")
	public List<DistributionItemsListTagRowDoc> tagList;

	@Schema(description = "运营者名称（缺省空串）", example = "")
	public String operator_name;

	@Schema(description = "店铺名称（enrichRows 回填字符串；基础态为 []）", example = "张三店铺")
	public Object distributor_name;

	@Schema(description = "持有方：supplier/distributor/self", example = "self")
	public String item_holder;

	@Schema(description = "供应商名称（缺省空串）", example = "")
	public String supplier_name;

	@Schema(description = "毛利率（百分比字符串或「-」）", example = "-")
	public String gross_profit_rate;

	@Schema(description = "佣金比例（缺省 0）", example = "0")
	public Integer commission_ratio;

	@Schema(description = "主类目名称（缺省空串）", example = "")
	public String itemMainCatName;

	@Schema(description = "销售类目名称（[名称] 字符串数组）")
	public List<String> itemCatName;

	@Schema(description = "供应商 ID", nullable = true, example = "0")
	public Long supplier_id;

	@Schema(description = "店铺（分销员）ID", nullable = true, example = "1")
	public Long distributor_id;

	@Schema(description = "品牌 ID", nullable = true, example = "0")
	public Long brand_id;

	@Schema(description = "上架状态（缺省 onsale）", nullable = true, example = "onsale")
	public String approve_status;

	@Schema(description = "审核状态（空 → null）", nullable = true)
	public String audit_status;

	@Schema(description = "审核原因", nullable = true)
	public String audit_reason;

	@Schema(description = "商品编码", nullable = true)
	public String item_bn;

	@Schema(description = "条形码", nullable = true)
	public String barcode;

	@Schema(description = "简介（多语言可覆盖）", nullable = true)
	public String brief;

	@Schema(description = "是否默认 SKU（enrichRows 归一 0/1）", example = "1")
	public Integer is_default;

	@Schema(description = "默认 SKU ID（缺省 0；standard 模式 ≤0 → item_id）", example = "0")
	public Long default_item_id;

	@Schema(description = "供应商商品 ID（缺省 0）", example = "0")
	public Long supplier_item_id;

	@Schema(description = "市场价（分）", nullable = true)
	public Long market_price;

	@Schema(description = "成本价（分）", nullable = true)
	public Long cost_price;

	@Schema(description = "货品编码", nullable = true)
	public String goods_bn;

	@Schema(description = "运费模板 ID", nullable = true)
	public Long templates_id;

	@Schema(description = "排序（缺省 0）", example = "0")
	public Long sort;

	@Schema(description = "重量（十进制字符串）", nullable = true, example = "0")
	public String weight;

	@Schema(description = "体积", nullable = true)
	public Double volume;

	@Schema(description = "返利（字符串，缺省空串）", example = "")
	public String rebate;

	@Schema(description = "返利配置（JSON 解析）")
	public Object rebate_conf;

	@Schema(description = "返利类型（缺省 default）", example = "default")
	public String rebate_type;

	@Schema(description = "是否赠品（Boolean，缺省 false）", example = "false")
	public Boolean is_gift;

	@Schema(description = "是否上架（缺省 1）", example = "1")
	public Long is_market;

	@Schema(description = "图片生成二维码（JSON 布尔数组，缺省 []）")
	public Object pics_create_qrcode;

	@Schema(description = "视频类型（缺省 local）", example = "local")
	public String video_type;

	@Schema(description = "视频", nullable = true)
	public String videos;

	@Schema(description = "视频封面", nullable = true)
	public String video_pic_url;

	@Schema(description = "详情（多语言可覆盖）", nullable = true)
	public String intro;

	@Schema(description = "购买协议", nullable = true)
	public String purchase_agreement;

	@Schema(description = "启用协议（Boolean，缺省 false）", example = "false")
	public Boolean enable_agreement;

	@Schema(description = "展示规格图（Boolean，缺省 false）", example = "false")
	public Boolean is_show_specimg;

	@Schema(description = "日期类型", nullable = true)
	public String date_type;

	@Schema(description = "开始日期", nullable = true)
	public Integer begin_date;

	@Schema(description = "结束日期", nullable = true)
	public Integer end_date;

	@Schema(description = "固定期限", nullable = true)
	public Integer fixed_term;

	@Schema(description = "是否积分商品（Boolean）", nullable = true)
	public Boolean is_point;

	@Schema(description = "积分（缺省 0）", nullable = true)
	public Integer point;

	@Schema(description = "商品来源（缺省 mall）", example = "mall")
	public String item_source;

	@Schema(description = "数据来源（缺省空串）", example = "")
	public String data_source;

	@Schema(description = "税率", nullable = true)
	public Long tax_rate;

	@Schema(description = "跨境税率（缺省空串）", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "原产国 ID（缺省 0）", example = "0")
	public Long origincountry_id;

	@Schema(description = "税收策略 ID（缺省 0）", example = "0")
	public Long taxstrategy_id;

	@Schema(description = "税收编号（缺省 0）", example = "0")
	public Long taxation_num;

	@Schema(description = "区域 ID（字符串）", nullable = true)
	public String regions_id;

	@Schema(description = "区域（字符串）", nullable = true)
	public String regions;

	@Schema(description = "特殊类型（缺省 normal）", example = "normal")
	public String special_type;

	@Schema(description = "商品地址省", nullable = true)
	public String item_address_province;

	@Schema(description = "商品地址市", nullable = true)
	public String item_address_city;

	@Schema(description = "利润类型（缺省 0）", example = "0")
	public Long profit_type;

	@Schema(description = "利润额（缺省 0）", example = "0")
	public Long profit_fee;

	@Schema(description = "是否分润（Boolean，缺省 false）", example = "false")
	public Boolean is_profit;

	@Schema(description = "是否套餐（Boolean，缺省 false）", example = "false")
	public Boolean is_package;

	@Schema(description = "类型（缺省 0）", example = "0")
	public Long type;

	@Schema(description = "起购数（缺省 0）", example = "0")
	public Long start_num;

	@Schema(description = "发货时效（缺省 0）", example = "0")
	public Long delivery_time;

	@Schema(description = "单位", nullable = true)
	public String item_unit;

	@Schema(description = "功能", nullable = true)
	public String goods_function;

	@Schema(description = "系列", nullable = true)
	public String goods_series;

	@Schema(description = "颜色", nullable = true)
	public String goods_color;

	@Schema(description = "销量", nullable = true)
	public Integer sales;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer updated;

	@Schema(description = "是否药品（缺省 0）", example = "0")
	public Long is_medicine;

	@Schema(description = "是否处方药（缺省 0）", example = "0")
	public Long is_prescription;

	@Schema(description = "TDK 内容", nullable = true)
	public String tdk_content;

	@Schema(description = "是否疫情登记（缺省 0）", example = "0")
	public Long is_epidemic;

	@Schema(description = "公司 ID", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "审核日期", nullable = true)
	public Integer audit_date;

	@Schema(description = "是否淘宝（缺省 0）", example = "0")
	public Long is_taobao;

	@Schema(description = "item_id 镜像")
	public Long itemId;

	@Schema(description = "consume_type 镜像")
	public String consumeType;

	@Schema(description = "item_name 镜像")
	public String itemName;

	@Schema(description = "item_bn 镜像")
	public String itemBn;

	@Schema(description = "company_id 镜像")
	public Long companyId;

	@Schema(description = "虚拟库存标记（store!=0 → 1，否则 0）", example = "1")
	public Integer v_store;

	@Schema(description = "原产国名称（type=1 且有效 → 名称，否则空串）", example = "")
	public String origincountry_name;

	@Schema(description = "原产国图片（type=1 且有效 → URL，否则空串）", example = "")
	public String origincountry_img_url;

	@Schema(description = "规格列表（standard 模式；嵌套 spec_name/spec_value_name 等，缺省 []）")
	public Object item_spec;

	@Schema(description = "规格描述（standard 模式；spec_name:spec_value 逗号拼接，缺省空串）", example = "")
	public String item_spec_desc;

	@Schema(description = "药品类型（platform 药品行）", nullable = true)
	public String medicine_type;

	@Schema(description = "通用名（platform 药品行）", nullable = true)
	public String common_name;

	@Schema(description = "剂量（platform 药品行）", nullable = true)
	public String dosage;

	@Schema(description = "规格（platform 药品行）", nullable = true)
	public String spec;

	@Schema(description = "包装规格（platform 药品行）", nullable = true)
	public String packing_spec;

	@Schema(description = "生产厂家（platform 药品行）", nullable = true)
	public String manufacturer;

	@Schema(description = "批准文号（platform 药品行）", nullable = true)
	public String approval_number;

	@Schema(description = "单位（platform 药品行）", nullable = true)
	public String unit;

	@Schema(description = "是否处方药（platform 药品行）", nullable = true)
	public Integer medicine_is_prescription;

	@Schema(description = "特殊通用名（platform 药品行）", nullable = true)
	public String special_common_name;

	@Schema(description = "特殊规格（platform 药品行）", nullable = true)
	public String special_spec;

	@Schema(description = "药品审核状态（platform 药品行）", nullable = true)
	public String medicine_audit_status;

	@Schema(description = "药品审核原因（platform 药品行）", nullable = true)
	public String medicine_audit_reason;

	@Schema(description = "药品商品类型（platform 药品行）", nullable = true)
	public String medicine_item_type;

	@Schema(description = "使用提示（platform 药品行）", nullable = true)
	public String use_tip;

	@Schema(description = "症状（platform 药品行）", nullable = true)
	public String symptom;

	@Schema(description = "最大数量（platform 药品行）", nullable = true)
	public Integer max_num;

	@Schema(name = "DistributionItemsListTagRow", description = "商品标签行（buildTagLists 恒 12 键）")
	public static class DistributionItemsListTagRowDoc {

		@Schema(description = "商品 ID", example = "1")
		public Long item_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "标签 ID", example = "3")
		public Long tag_id;

		@Schema(description = "标签名称（缺省空串）", example = "优质")
		public String tag_name;

		@Schema(description = "标签颜色（缺省空串）", example = "")
		public String tag_color;

		@Schema(description = "字体颜色（缺省空串）", example = "")
		public String font_color;

		@Schema(description = "标签描述", nullable = true)
		public String description;

		@Schema(description = "店铺 ID（缺省 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "前端展示（缺省 0）", example = "0")
		public Integer front_show;

		@Schema(description = "标签图标", nullable = true)
		public String tag_icon;

		@Schema(description = "创建时间", nullable = true)
		public Integer created;

		@Schema(description = "更新时间", nullable = true)
		public Integer updated;
	}

	@Schema(name = "DistributionItemsListTypeLabel", description = "类型标签（relTypeToLabelMap 恒 11 键，camelCase）")
	public static class DistributionItemsListTypeLabelDoc {

		@Schema(description = "商品 ID（字符串）", nullable = true)
		public String itemId;

		@Schema(description = "标签 ID（字符串）", nullable = true)
		public String labelId;

		@Schema(description = "标签名称", nullable = true)
		public String labelName;

		@Schema(description = "标签价格", nullable = true)
		public Object labelPrice;

		@Schema(description = "数量类型", nullable = true)
		public Object numType;

		@Schema(description = "数量（字符串）", nullable = true)
		public String num;

		@Schema(description = "是否不限数量", nullable = true)
		public Object isNotLimitNum;

		@Schema(description = "限时（字符串）", nullable = true)
		public String limitTime;

		@Schema(description = "公司 ID（字符串）", nullable = true)
		public String companyId;

		@Schema(description = "创建时间", nullable = true)
		public Integer created;

		@Schema(description = "更新时间", nullable = true)
		public Integer updated;
	}
}