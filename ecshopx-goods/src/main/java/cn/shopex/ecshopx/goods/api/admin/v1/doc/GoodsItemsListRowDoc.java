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
 * 仅 OpenAPI 文档；商品列表标准行（{@code GoodsItemsListRowMapper.toRow} 全量键 + 驼峰镜像）。
 * 数值键经 putNum 统一为 Long（null 保留 null）；putNullableInteger 保留 Integer。
 * 复用端点须自行叠加富化：多语言覆盖 item_name/brief/intro（{@code ItemsListMultiLangApplier}）、
 * type_labels（{@code ItemsSkuListAssembler.applyTypeLabels}，items_rel_type，created 倒序）等。
 * 常量占位键：item_cat_id/promotion_activity/tagList/distributor_name/itemCatName 恒 []，
 * operator_name/supplier_name/itemMainCatName 恒 ""，activity_price 恒 null，commission_ratio 恒 0。
 */
@Schema(name = "GoodsItemsListRow", description = "商品列表标准行（toRow 全量键 + 驼峰镜像；富化键见各端点说明）")
public class GoodsItemsListRowDoc {

	@Schema(description = "商品 ID", example = "101")
	public Long item_id;

	@Schema(description = "产品 SPU ID", example = "11")
	public Long goods_id;

	@Schema(description = "商品名称（多语言端点按请求语种覆盖）", example = "口罩")
	public String item_name;

	@Schema(description = "销售价（单位分）", example = "10000")
	public Long price;

	@Schema(description = "库存（可 null）", example = "100", nullable = true)
	public Long store;

	@Schema(description = "是否单规格（DB 串 true/1 → true，其余 false）", example = "true")
	public Boolean nospec;

	@Schema(description = "商品主类目（原始串，可 null）", example = "1", nullable = true)
	public String item_category;

	@Schema(description = "主类目 ID（数字串 → Long；非数字 → 原串；空 → \"\"）", example = "1")
	public Object item_main_cat_id;

	@Schema(description = "分类 ID 列表占位（恒 []）", example = "[]")
	public List<Object> item_cat_id;

	@Schema(description = "商品类型（services 服务商品 / normal 普通商品；缺省 services）", example = "normal")
	public String item_type;

	@Schema(description = "核销类型（every/all；缺省 every）", example = "every")
	public String consume_type;

	@Schema(description = "图片（JSON 数组 → 字符串数组；JSON 字符串列 → 原串；空/非法 → []）", example = "[]")
	public Object pics;

	@Schema(description = "其他产品资料（对象数组 [{name,url,size?}]；空/非法 → []）", example = "[]")
	public List<Object> other_product_materials;

	@Schema(description = "类型标签（富化键：items_rel_type 关联，created 倒序；未富化端点恒 []）")
	public List<GoodsItemsTypeLabelDoc> type_labels;

	@Schema(description = "品牌图片（可 null）", example = "", nullable = true)
	public String brand_logo;

	@Schema(description = "商品品牌（可 null）", example = "", nullable = true)
	public String goods_brand;

	@Schema(description = "促销活动占位（恒 []）", example = "[]")
	public List<Object> promotion_activity;

	@Schema(description = "活动价占位（恒 null）", nullable = true)
	public Object activity_price;

	@Schema(description = "标签列表占位（恒 []）", example = "[]")
	public List<Object> tagList;

	@Schema(description = "操作员名占位（恒 \"\"）", example = "")
	public String operator_name;

	@Schema(description = "店铺名占位（恒 []）", example = "[]")
	public List<Object> distributor_name;

	@Schema(description = "商品持有方（supplier_id>0 → supplier，否则 self）", example = "self")
	public String item_holder;

	@Schema(description = "供应商名占位（恒 \"\"）", example = "")
	public String supplier_name;

	@Schema(description = "毛利率（成本为空/0 或售价≤成本 → \"-\"；否则 (price-cost)*100/price 两位小数 DOWN + \"%\"）", example = "50.00%")
	public String gross_profit_rate;

	@Schema(description = "佣金比例占位（恒 0）", example = "0")
	public Integer commission_ratio;

	@Schema(description = "主类目名占位（恒 \"\"）", example = "")
	public String itemMainCatName;

	@Schema(description = "分类名占位（恒 []）", example = "[]")
	public List<Object> itemCatName;

	@Schema(description = "供应商 ID", example = "0")
	public Long supplier_id;

	@Schema(description = "店铺 ID（0 商城商品）", example = "0")
	public Long distributor_id;

	@Schema(description = "品牌 ID", example = "0")
	public Long brand_id;

	@Schema(description = "商品状态（onsale/offline_sale/instock/only_show）", example = "onsale")
	public String approve_status;

	@Schema(description = "审核状态（submitting/approved/processing/rejected；空串 → null）", example = "approved", nullable = true)
	public String audit_status;

	@Schema(description = "审核拒绝原因（可 null）", example = "", nullable = true)
	public String audit_reason;

	@Schema(description = "商品编号（可 null）", example = "BN001", nullable = true)
	public String item_bn;

	@Schema(description = "商品 URL 别名（条件输出：仅自营平台默认 SKU 非空时下发，未设置不下发该键；多规格子 SKU 详情回填默认 SKU 值）", example = "openmove")
	public String url_key;

	@Schema(description = "商品条形码（可 null）", example = "", nullable = true)
	public String barcode;

	@Schema(description = "简洁描述（可 null；多语言端点按请求语种覆盖）", example = "", nullable = true)
	public String brief;

	@Schema(description = "是否默认商品（可 null）", example = "true", nullable = true)
	public Boolean is_default;

	@Schema(description = "默认商品 ID", example = "0")
	public Long default_item_id;

	@Schema(description = "供应商商品 ID（null → 0）", example = "0")
	public Long supplier_item_id;

	@Schema(description = "原价（单位分）", example = "12000")
	public Long market_price;

	@Schema(description = "成本价（单位分）", example = "5000")
	public Long cost_price;

	@Schema(description = "产品编号（可 null）", example = "", nullable = true)
	public String goods_bn;

	@Schema(description = "运费模板 ID（可 null）", example = "0", nullable = true)
	public Long templates_id;

	@Schema(description = "商品排序", example = "0")
	public Long sort;

	@Schema(description = "商品重量（十进制字符串，如 \"0\"；可 null）", example = "0", nullable = true)
	public String weight;

	@Schema(description = "商品体积（JSON 数字，可 null）", example = "0", nullable = true)
	public Double volume;

	@Schema(description = "推广商品（1已选择/0未选择/2申请加入/3拒绝；null → \"\"）", example = "0")
	public String rebate;

	@Schema(description = "分销配置（JSON 列解析为 JsonNode；空/非法 → null）", nullable = true)
	public Object rebate_conf;

	@Schema(description = "分佣计算方式（缺省 default）", example = "default")
	public String rebate_type;

	@Schema(description = "是否赠品（null → false）", example = "false")
	public Boolean is_gift;

	@Schema(description = "供应商控制是否可售（0不可售/1可售）", example = "1")
	public Long is_market;

	@Schema(description = "图片是否生成小程序码（JSON boolean 数组；空/非法 → []）", example = "[]")
	public List<Object> pics_create_qrcode;

	@Schema(description = "视频类型（local/tencent；缺省 local）", example = "local")
	public String video_type;

	@Schema(description = "视频（可 null）", example = "", nullable = true)
	public String videos;

	@Schema(description = "视频封面图（可 null）", example = "", nullable = true)
	public String video_pic_url;

	@Schema(description = "图文详情（可 null；多语言端点按请求语种覆盖）", example = "", nullable = true)
	public String intro;

	@Schema(description = "购买协议（可 null）", example = "", nullable = true)
	public String purchase_agreement;

	@Schema(description = "开启购买协议（null → false）", example = "false")
	public Boolean enable_agreement;

	@Schema(description = "详情页是否显示规格图片（null → false）", example = "false")
	public Boolean is_show_specimg;

	@Schema(description = "有效期类型（DATE_TYPE_FIX_TIME_RANGE/DATE_TYPE_FIX_TERM；可 null）", example = "DATE_TYPE_FIX_TERM", nullable = true)
	public String date_type;

	@Schema(description = "有效期开始时间（Unix 秒，可 null）", example = "1700000000", nullable = true)
	public Integer begin_date;

	@Schema(description = "有效期结束时间（Unix 秒，可 null）", example = "1700086400", nullable = true)
	public Integer end_date;

	@Schema(description = "有效期固定天数（可 null）", example = "30", nullable = true)
	public Integer fixed_term;

	@Schema(description = "是否积分兑换（可 null）", example = "false", nullable = true)
	public Boolean is_point;

	@Schema(description = "积分个数（可 null）", example = "0", nullable = true)
	public Integer point;

	@Schema(description = "商品来源（mall/distributor/openapi；缺省 mall）", example = "mall")
	public String item_source;

	@Schema(description = "数据来源（supplier_goods 供应商货源；缺省 \"\"）", example = "")
	public String data_source;

	@Schema(description = "税率（百分之～/100）", example = "0")
	public Long tax_rate;

	@Schema(description = "跨境税率（百分比字符串，两位小数；null → \"\"）", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "产地国 ID", example = "0")
	public Long origincountry_id;

	@Schema(description = "税费策略 ID", example = "0")
	public Long taxstrategy_id;

	@Schema(description = "计税单位份数", example = "0")
	public Long taxation_num;

	@Schema(description = "产地地区 ID（原始串，可 null）", example = "", nullable = true)
	public String regions_id;

	@Schema(description = "产地地区（原始串，可 null）", example = "", nullable = true)
	public String regions;

	@Schema(description = "商品特殊类型（normal/drug；缺省 normal）", example = "normal")
	public String special_type;

	@Schema(description = "产地省（可 null）", example = "", nullable = true)
	public String item_address_province;

	@Schema(description = "产地市（可 null）", example = "", nullable = true)
	public String item_address_city;

	@Schema(description = "分润类型（0配置/1主类目/2比例/3金额）", example = "0")
	public Long profit_type;

	@Schema(description = "分润金额（单位分，冗余字段）", example = "0")
	public Long profit_fee;

	@Schema(description = "是否支持分润（null → false）", example = "false")
	public Boolean is_profit;

	@Schema(description = "是否打包产品（null → false）", example = "false")
	public Boolean is_package;

	@Schema(description = "商品类型（0普通/1跨境）", example = "0")
	public Long type;

	@Schema(description = "起订量", example = "0")
	public Long start_num;

	@Schema(description = "发货时间（天）", example = "0")
	public Long delivery_time;

	@Schema(description = "商品计量单位（可 null）", example = "件", nullable = true)
	public String item_unit;

	@Schema(description = "商品功能（可 null）", example = "", nullable = true)
	public String goods_function;

	@Schema(description = "商品系列（可 null）", example = "", nullable = true)
	public String goods_series;

	@Schema(description = "商品颜色（可 null）", example = "", nullable = true)
	public String goods_color;

	@Schema(description = "销量（可 null）", example = "0", nullable = true)
	public Integer sales;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700000000", nullable = true)
	public Integer updated;

	@Schema(description = "是否药品（0否/1是）", example = "0")
	public Long is_medicine;

	@Schema(description = "是否处方药（0否/1是）", example = "0")
	public Long is_prescription;

	@Schema(description = "tdk 详情（可 null）", example = "", nullable = true)
	public String tdk_content;

	@Schema(description = "是否疫情登记商品（0否/1是）", example = "0")
	public Long is_epidemic;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "商品审核时间（Unix 秒，可 null）", example = "1700000000", nullable = true)
	public Integer audit_date;

	@Schema(description = "是否淘宝商品（0否/1是）", example = "0")
	public Long is_taobao;

	@Schema(description = "商品 ID 驼峰镜像（同 item_id）", example = "101")
	public Long itemId;

	@Schema(description = "核销类型驼峰镜像（同 consume_type）", example = "every")
	public String consumeType;

	@Schema(description = "商品名称驼峰镜像（同 item_name）", example = "口罩")
	public String itemName;

	@Schema(description = "商品编号驼峰镜像（同 item_bn）", example = "BN001")
	public String itemBn;

	@Schema(description = "公司 ID 驼峰镜像（同 company_id）", example = "1")
	public Long companyId;

	@Schema(name = "GoodsItemsTypeLabel", description = "类型标签（items_rel_type；camelCase 键；created 倒序）")
	public static class GoodsItemsTypeLabelDoc {

		@Schema(description = "商品 ID（字符串，可 null）", example = "101", nullable = true)
		public String itemId;

		@Schema(description = "标签 ID（字符串，可 null）", example = "1", nullable = true)
		public String labelId;

		@Schema(description = "标签名", example = "热销")
		public String labelName;

		@Schema(description = "标签价（单位分，可 null）", example = "0", nullable = true)
		public Integer labelPrice;

		@Schema(description = "数量类型", example = "")
		public String numType;

		@Schema(description = "数量（字符串，可 null）", example = "0", nullable = true)
		public String num;

		@Schema(description = "是否不限数量（缺省 2）", example = "2")
		public Integer isNotLimitNum;

		@Schema(description = "限时（字符串，可 null）", example = "0", nullable = true)
		public String limitTime;

		@Schema(description = "公司 ID（字符串，可 null）", example = "1", nullable = true)
		public String companyId;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000", nullable = true)
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700000000", nullable = true)
		public Integer updated;
	}
}