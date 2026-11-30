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
 * 仅 OpenAPI 文档；社区商品列表行。SQL 为 {@code SELECT i.*, c.min_delivery_num, c.sort AS community_item_sort}
 * （items 84 列）+ 服务装饰：sort 覆盖为社区排序、nospec 转布尔、pics 解析数组、store 覆盖 SKU 合计、
 * 追加 min_delivery_num/item_main_cat_id/item_cat_id/tagList/itemMainCatName/itemCatName = 90 键。
 */
@Schema(name = "CommunityItemsListRow", description = "社区商品列表行（84 items 列 + min_delivery_num + 5 派生键 = 90 键）")
public class CommunityItemsListRowDoc {

	@Schema(description = "商品ID", example = "1001")
	public Long item_id;

	@Schema(description = "商品类型，services：服务商品，normal: 普通商品", example = "normal")
	public String item_type;

	@Schema(description = "商品主类目", nullable = true)
	public String item_category;

	@Schema(description = "核销类型：every 每个物料各核销一次 / all 全部物料整体核销一次（缺省 every）", example = "every")
	public String consume_type;

	@Schema(description = "商品名称", example = "示例商品")
	public String item_name;

	@Schema(description = "商品编号", example = "BN1001")
	public String item_bn;

	@Schema(description = "商品条形码", example = "6900000000001")
	public String barcode;

	@Schema(description = "简洁的描述")
	public String brief;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "销售价,单位为‘分’", example = "100")
	public Integer price;

	@Schema(description = "成本价,单位为‘分’", nullable = true)
	public Integer cost_price;

	@Schema(description = "商品计量单位", nullable = true)
	public String item_unit;

	@Schema(description = "商品特殊类型 drug 处方药 normal 普通商品", nullable = true)
	public String special_type;

	@Schema(description = "产地省", nullable = true)
	public String item_address_province;

	@Schema(description = "产地市", nullable = true)
	public String item_address_city;

	@Schema(description = "产地地区id", nullable = true)
	public String regions_id;

	@Schema(description = "产地地区", nullable = true)
	public String regions;

	@Schema(description = "库存（**dealListStore 按 goods 维度 SKU 库存合计覆盖**，无合计保留原值）", nullable = true, example = "10")
	public Integer store;

	@Schema(description = "销量", nullable = true, example = "0")
	public Integer sales;

	@Schema(description = "分销配置", nullable = true)
	public String rebate_conf;

	@Schema(description = "推广商品 1已选择 0未选择 2申请加入 3拒绝", nullable = true)
	public Integer rebate;

	@Schema(description = "分佣计算方式", nullable = true)
	public String rebate_type;

	@Schema(description = "商品状态 onsale 前台可销售，offline_sale前端不展示，instock 不可销售, only_show 前台仅展示", example = "onsale")
	public String approve_status;

	@Schema(description = "审核状态 submitting待提交 approved成功 processing审核中 rejected审核拒绝", nullable = true, example = "approved")
	public String audit_status;

	@Schema(description = "审核拒绝原因", nullable = true)
	public String audit_reason;

	@Schema(description = "原价,单位为‘分’", example = "120")
	public Integer market_price;

	@Schema(description = "商品功能", nullable = true)
	public String goods_function;

	@Schema(description = "商品系列", nullable = true)
	public String goods_series;

	@Schema(description = "商品颜色", nullable = true)
	public String goods_color;

	@Schema(description = "商品品牌", nullable = true)
	public String goods_brand;

	@Schema(description = "商品是否为默认商品", nullable = true)
	public Boolean is_default;

	@Schema(description = "默认商品ID", nullable = true)
	public Long default_item_id;

	@Schema(description = "产品ID", nullable = true, example = "2001")
	public Long goods_id;

	@Schema(description = "是否单规格（**转布尔**：true/\"1\"（忽略大小写）/数字 1 → true，其余 false）", nullable = true, example = "true")
	public Boolean nospec;

	@Schema(description = "商品重量", nullable = true)
	public Double weight;

	@Schema(description = "排序（**覆盖为 community_items.sort 社区排序**，缺省 0；非 goods 表 sort）", example = "0")
	public Integer sort;

	@Schema(description = "是否为疫情需要登记的商品  1:是 0:否", nullable = true)
	public Integer is_epidemic;

	@Schema(description = "运费模板id", nullable = true)
	public Integer templates_id;

	@Schema(description = "图片（库 JSON 解析回数组；空/解析失败 null）", nullable = true)
	public List<Object> pics;

	@Schema(description = "其他产品资料", nullable = true)
	public String other_product_materials;

	@Schema(description = "图片是否生成小程序码", nullable = true)
	public String pics_create_qrcode;

	@Schema(description = "视频类型 local:本地视频 tencent:腾讯视频")
	public String video_type;

	@Schema(description = "视频", nullable = true)
	public String videos;

	@Schema(description = "视频封面图", nullable = true)
	public String video_pic_url;

	@Schema(description = "图文详情", nullable = true)
	public String intro;

	@Schema(description = "购买协议", nullable = true)
	public String purchase_agreement;

	@Schema(description = "详情页是否显示规格图片")
	public Boolean is_show_specimg;

	@Schema(description = "开启购买协议")
	public Boolean enable_agreement;

	@Schema(description = "有效期的类型, DATE_TYPE_FIX_TIME_RANGE:指定日期范围内, DATE_TYPE_FIX_TERM:固定天数后", nullable = true)
	public String date_type;

	@Schema(description = "有效期开始时间", nullable = true)
	public Integer begin_date;

	@Schema(description = "有效期结束时间", nullable = true)
	public Integer end_date;

	@Schema(description = "有效期的有效天数", nullable = true)
	public Integer fixed_term;

	@Schema(description = "品牌图片", nullable = true)
	public String brand_logo;

	@Schema(description = "是否积分兑换 true可以 false不可以", nullable = true)
	public Boolean is_point;

	@Schema(description = "积分个数", nullable = true)
	public Integer point;

	@Schema(description = "店铺id,为0时表示该商品为商城商品，否则为店铺自有商品", example = "0")
	public Integer distributor_id;

	@Schema(description = "商品体积", nullable = true)
	public Double volume;

	@Schema(description = "商品来源:mall:主商城;distributor:店铺自有;openapi:开放接口;")
	public String item_source;

	@Schema(description = "品牌id", nullable = true)
	public Integer brand_id;

	@Schema(description = "税率, 百分之～/100")
	public Integer tax_rate;

	@Schema(description = "跨境税率，百分比，小数点2位")
	public String crossborder_tax_rate;

	@Schema(description = "分润类型：0 配置分润 / 1 主类目分润 / 2 商品指定比例 / 3 商品指定金额（缺省 0）", nullable = true, example = "0")
	public Integer profit_type;

	@Schema(description = "产地国id")
	public Long origincountry_id;

	@Schema(description = "税费策略id")
	public Long taxstrategy_id;

	@Schema(description = "计税单位份数")
	public Integer taxation_num;

	@Schema(description = "分润金额,单位为分 冗余字段", nullable = true)
	public Integer profit_fee;

	@Schema(description = "商品类型，0普通，1跨境商品，可扩展")
	public Integer type;

	@Schema(description = "是否支持分润", nullable = true)
	public Boolean is_profit;

	@Schema(description = "是否为药品，0否 1是")
	public Integer is_medicine;

	@Schema(description = "是否为处方药，0否 1是")
	public Integer is_prescription;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer updated;

	@Schema(description = "是否为赠品", nullable = true)
	public Boolean is_gift;

	@Schema(description = "是否为打包产品", nullable = true)
	public Boolean is_package;

	@Schema(description = "tdk详情", nullable = true)
	public String tdk_content;

	@Schema(description = "供应商id")
	public Integer supplier_id;

	@Schema(description = "供应商商品id")
	public Integer supplier_item_id;

	@Schema(description = "供应商控制商品是否可售，0不可售，1可售")
	public Integer is_market;

	@Schema(description = "产品编号", nullable = true)
	public String goods_bn;

	@Schema(description = "供应商货号", nullable = true)
	public String supplier_goods_bn;

	@Schema(description = "商品审核时间", nullable = true)
	public Integer audit_date;

	@Schema(description = "起订量", nullable = true)
	public Integer start_num;

	@Schema(description = "发货时间，如2，表示2天发货", nullable = true)
	public Integer delivery_time;

	@Schema(description = "是否淘宝商品", nullable = true)
	public Integer is_taobao;


	// ── community_items 列与派生键 ──

	@Schema(description = "社区起送量（community_items.min_delivery_num）", example = "10")
	public Integer min_delivery_num;

	@Schema(description = "主类目 id（item_category 原值字符串；null 为空串）", example = "5")
	public String item_main_cat_id;

	@Schema(description = "关联类目 id 数组（items_rel_cats 去重；无关联 []）", example = "[5,6]")
	public List<Long> item_cat_id;

	@Schema(
			description = "标签数组（元素 12 键：item_id/company_id/tag_id/tag_name/tag_color/font_color/description/"
					+ "distributor_id/front_show/tag_icon/created/updated；标签查无时空串/0/null 兜底；无标签 []）",
			example = "[{\"item_id\":1001,\"company_id\":1,\"tag_id\":3,\"tag_name\":\"新品\","
					+ "\"tag_color\":\"#FF0000\",\"font_color\":\"#FFFFFF\",\"description\":null,"
					+ "\"distributor_id\":0,\"front_show\":1,\"tag_icon\":null,"
					+ "\"created\":1700000000,\"updated\":1700000000}]")
	public List<Object> tagList;

	@Schema(description = "主类目名称（查无/非法空串）", example = "生鲜")
	public String itemMainCatName;

	@Schema(description = "关联类目名称数组（每项带方括号，如 [生鲜]；无关联 []）", example = "[\"[生鲜]\"]")
	public List<String> itemCatName;
}
