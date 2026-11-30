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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；活动列表 items 元素（community_activity_item 14 键快照与 items 80 列行合并，
 * 右覆盖左：item_id/goods_id/item_name/price/cost_price/market_price/store/created/updated 等取 items 现值）。
 * 87 基础键 + 8 派生（itemId/consumeType/itemName/itemBn/companyId/item_main_cat_id/item_cat_id/type_labels）
 * = 95 键；多规格时另有条件键 spec_items（同构元素数组，含自身副本，文档以 ref 防自引用）。
 */
@Schema(name = "CommunityActivityItemRow", description = "活动商品行（95 键 + 条件 spec_items = 96；快照键被 items 现值覆盖）")
public class CommunityActivityItemRowDoc {

	@Schema(description = "活动商品行 id（community_activity_item.id 快照）")
	public Long id;

	@Schema(description = "活动 id（快照）")
	public Long activity_id;

	@Schema(description = "规格描述（快照）", nullable = true)
	public String item_spec_desc;

	@Schema(description = "简介（快照）", nullable = true)
	public String item_brief;

	@Schema(description = "图片（快照 JSON 字符串原样）", nullable = true)
	public String item_pics;

	@Schema(description = "活动商品创建时间（Unix 秒，快照）", nullable = true)
	public Integer created_at;

	@Schema(description = "活动商品更新时间（Unix 秒，快照）", nullable = true)
	public Integer updated_at;

	@Schema(description = "商品 id（items 现值覆盖快照）", nullable = true, example = "1001")
	public Long item_id;

	@Schema(description = "商品类型（空白兜底 services）", nullable = true, example = "normal")
	public String item_type;

	@Schema(description = "consume_type", nullable = true)
	public String consume_type;

	@Schema(description = "详情页是否显示规格图片")
	public Boolean is_show_specimg;

	@Schema(description = "库存（items 现值覆盖快照）", nullable = true, example = "10")
	public Integer store;

	@Schema(description = "商品条形码")
	public String barcode;

	@Schema(description = "销量", nullable = true)
	public Integer sales;

	@Schema(description = "商品状态 onsale 前台可销售，offline_sale前端不展示，instock 不可销售, only_show 前台仅展示", example = "onsale")
	public String approve_status;

	@Schema(description = "推广商品 1已选择 0未选择 2申请加入 3拒绝", nullable = true)
	public Integer rebate;

	@Schema(description = "分销配置（JSON 解析；非法原样）", nullable = true)
	public Object rebate_conf;

	@Schema(description = "成本价（分；items 现值覆盖快照）", nullable = true)
	public Integer cost_price;

	@Schema(description = "是否积分兑换 true可以 false不可以", nullable = true)
	public Boolean is_point;

	@Schema(description = "积分个数", nullable = true)
	public Integer point;

	@Schema(description = "商品来源:mall:主商城;distributor:店铺自有;openapi:开放接口;")
	public String item_source;

	@Schema(description = "产品 id（items 现值覆盖快照）", nullable = true, example = "2001")
	public Long goods_id;

	@Schema(description = "品牌id", nullable = true)
	public Integer brand_id;

	@Schema(description = "供应商控制商品是否可售，0不可售，1可售")
	public Integer is_market;

	@Schema(description = "商品名称（items 现值覆盖快照 item_name）", nullable = true, example = "示例商品")
	public String item_name;

	@Schema(description = "商品计量单位", nullable = true)
	public String item_unit;

	@Schema(description = "商品编号", example = "BN1001")
	public String item_bn;

	@Schema(description = "简洁的描述")
	public String brief;

	@Schema(description = "销售价（分；items 现值覆盖快照）", nullable = true, example = "100")
	public Integer price;

	@Schema(description = "原价（分；items 现值覆盖快照）", nullable = true, example = "120")
	public Integer market_price;

	@Schema(description = "商品特殊类型 drug 处方药 normal 普通商品", nullable = true)
	public String special_type;

	@Schema(description = "商品功能", nullable = true)
	public String goods_function;

	@Schema(description = "商品系列", nullable = true)
	public String goods_series;

	@Schema(description = "商品体积", nullable = true)
	public Double volume;

	@Schema(description = "供应商id")
	public Integer supplier_id;

	@Schema(description = "供应商商品id")
	public Integer supplier_item_id;

	@Schema(description = "商品颜色", nullable = true)
	public String goods_color;

	@Schema(description = "商品品牌", nullable = true)
	public String goods_brand;

	@Schema(description = "产地省", nullable = true)
	public String item_address_province;

	@Schema(description = "产地市", nullable = true)
	public String item_address_city;

	@Schema(description = "产地地区id", nullable = true)
	public String regions_id;

	@Schema(description = "产地地区", nullable = true)
	public String regions;

	@Schema(description = "品牌图片", nullable = true)
	public String brand_logo;

	@Schema(description = "商品排序")
	public Integer sort;

	@Schema(description = "运费模板id", nullable = true)
	public Integer templates_id;

	@Schema(description = "商品是否为默认商品", nullable = true)
	public Boolean is_default;

	@Schema(description = "是否单规格（**转布尔**：true/\"1\"/数字1 → true）", nullable = true, example = "true")
	public Boolean nospec;

	@Schema(description = "默认商品ID", nullable = true)
	public Long default_item_id;

	@Schema(description = "图片（库 JSON 解析回对象/数组；非法原样字符串）", nullable = true)
	public Object pics;

	@Schema(description = "图片小程序码标记（JSON 解析；非法原样）", nullable = true)
	public Object pics_create_qrcode;

	@Schema(description = "店铺id,为0时表示该商品为商城商品，否则为店铺自有商品", example = "0")
	public Integer distributor_id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "开启购买协议")
	public Boolean enable_agreement;

	@Schema(description = "有效期的类型, DATE_TYPE_FIX_TIME_RANGE:指定日期范围内, DATE_TYPE_FIX_TERM:固定天数后", nullable = true)
	public String date_type;

	@Schema(description = "商品主类目", nullable = true)
	public String item_category;

	@Schema(description = "分佣计算方式", nullable = true)
	public String rebate_type;

	@Schema(description = "商品重量", nullable = true)
	public Double weight;

	@Schema(description = "有效期开始时间", nullable = true)
	public Integer begin_date;

	@Schema(description = "有效期结束时间", nullable = true)
	public Integer end_date;

	@Schema(description = "有效期的有效天数", nullable = true)
	public Integer fixed_term;

	@Schema(description = "税率, 百分之～/100")
	public Integer tax_rate;

	@Schema(description = "created", example = "1700000000")
	public Integer created;

	@Schema(description = "updated", nullable = true)
	public Integer updated;

	@Schema(description = "视频类型 local:本地视频 tencent:腾讯视频")
	public String video_type;

	@Schema(description = "视频", nullable = true)
	public String videos;

	@Schema(description = "视频封面图", nullable = true)
	public String video_pic_url;

	@Schema(description = "审核状态 submitting待提交 approved成功 processing审核中 rejected审核拒绝", nullable = true, example = "approved")
	public String audit_status;

	@Schema(description = "审核拒绝原因", nullable = true)
	public String audit_reason;

	@Schema(description = "是否为赠品", nullable = true)
	public Boolean is_gift;

	@Schema(description = "是否为打包产品", nullable = true)
	public Boolean is_package;

	@Schema(description = "profit_type", nullable = true)
	public String profit_type;

	@Schema(description = "分润金额,单位为分 冗余字段", nullable = true)
	public Integer profit_fee;

	@Schema(description = "是否支持分润", nullable = true)
	public Boolean is_profit;

	@Schema(description = "跨境税率，百分比，小数点2位")
	public String crossborder_tax_rate;

	@Schema(description = "产地国id")
	public Long origincountry_id;

	@Schema(description = "税费策略id")
	public Long taxstrategy_id;

	@Schema(description = "计税单位份数")
	public Integer taxation_num;

	@Schema(description = "商品类型，0普通，1跨境商品，可扩展")
	public Integer type;

	@Schema(description = "tdk详情", nullable = true)
	public String tdk_content;

	@Schema(description = "是否为疫情需要登记的商品  1:是 0:否", nullable = true)
	public Integer is_epidemic;

	@Schema(description = "产品编号", nullable = true)
	public String goods_bn;

	@Schema(description = "商品审核时间", nullable = true)
	public Integer audit_date;

	@Schema(description = "是否药品 0/1（null 兜底 0）", nullable = true)
	public Integer is_medicine;

	@Schema(description = "是否为处方药，0否 1是")
	public Integer is_prescription;

	@Schema(description = "起订量", nullable = true)
	public Integer start_num;

	@Schema(description = "发货时间，如2，表示2天发货", nullable = true)
	public Integer delivery_time;

	@Schema(description = "是否淘宝商品", nullable = true)
	public Integer is_taobao;


	// ── itemsEntityToListRowMap 派生键 ──

	@Schema(description = "商品 id camel 别名（=item_id）", nullable = true, example = "1001")
	public Long itemId;

	@Schema(description = "核销类型 camel 别名（null 转空串）", example = "every")
	public String consumeType;

	@Schema(description = "商品名称 camel 别名（null 转空串）", example = "示例商品")
	public String itemName;

	@Schema(description = "商品编号 camel 别名（null 转空串）", example = "BN1001")
	public String itemBn;

	@Schema(description = "公司 id camel 别名（=company_id）", nullable = true, example = "1")
	public Long companyId;

	@Schema(description = "主类目 id（=item_category 原值）", nullable = true, example = "5")
	public String item_main_cat_id;

	@Schema(description = "关联类目（本接口恒 null）", nullable = true)
	public Object item_cat_id;

	@Schema(description = "类型标签（本接口恒 []）", example = "[]")
	public List<Object> type_labels;

	@io.swagger.v3.oas.annotations.media.ArraySchema(
			schema = @Schema(ref = "#/components/schemas/CommunityActivityItemRow"),
			arraySchema = @Schema(description = "多规格聚合（条件键：同 goods 多 SKU 时出现；元素为同构商品行，"
					+ "首元素为默认商品行副本，可再含 spec_items；ref 防自引用展开）"))
	public List<Object> spec_items;
}
