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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;


/**
 * 仅 OpenAPI 文档；评价详情 itemInfo 元素（**普通商品分支**，TradeRateAdminDetailService.getTradeRateInfo:111-128）。
 * order_type≠pointsmall → TradeRateMapper.selectItemsRowMapByItemIdAndCompanyId（**SELECT * FROM items 原始行**，
 * TradeRateMapper.xml:89-95；列集证据 goods/domain/Items @MpField，data_source exist=false 非表列不计）。
 * **resultType=map 且未注册 ObjectWrapperFactory（MybatisPlusCommonConfig 仅分页插件）→ 键保持数据库 snake_case 原样**
 * （mapUnderscoreToCamelCase 只影响 POJO 映射，MapWrapper.findProperty 原样返回）。
 * 行 = items 84 列 + total_fee 覆盖（订单行〔company_id+order_id+item_id〕查有取其 total_fee，查无 null）= **85 键**。
 * item_id null/查无 → 空行仅 {total_fee:null}。json_array 列（rebate_conf/pics/other_product_materials/pics_create_qrcode）为存储 JSON 字符串原样，不解码。
 */
@Schema(name = "OrdersTradeRateDetailItemRow")
public class OrdersTradeRateDetailItemRowDoc {

	@Schema(description = "商品ID", example = "1")
	public Long item_id;

	@Schema(description = "商品类型，services：服务商品，normal: 普通商品", example = "normal")
	public String item_type;

	@Schema(description = "商品主类目", example = "")
	public String item_category;

	@Schema(description = "核销类型，every：每个物料都要核销(例如3个物料要核销3次)，all：所有物料作为一个整体核销一次(例如3个物料只需要核销1次)", example = "")
	public String consume_type;

	@Schema(description = "商品名称", example = "示例商品")
	public String item_name;

	@Schema(description = "商品编号", example = "BN001")
	public String item_bn;

	@Schema(description = "商品条形码", example = "")
	public String barcode;

	@Schema(description = "简洁的描述", example = "")
	public String brief;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "销售价,单位为‘分’", example = "9900")
	public Integer price;

	@Schema(description = "成本价,单位为‘分’", example = "0")
	public Integer cost_price;

	@Schema(description = "商品计量单位", example = "")
	public String item_unit;

	@Schema(description = "商品特殊类型 drug 处方药 normal 普通商品", example = "")
	public String special_type;

	@Schema(description = "产地省", example = "")
	public String item_address_province;

	@Schema(description = "产地市", example = "")
	public String item_address_city;

	@Schema(description = "产地地区id", example = "")
	public String regions_id;

	@Schema(description = "产地地区", example = "")
	public String regions;

	@Schema(description = "库存", example = "100")
	public Integer store;

	@Schema(description = "销量", example = "10")
	public Integer sales;

	@Schema(description = "分销配置", example = "")
	public String rebate_conf;

	@Schema(description = "推广商品 1已选择 0未选择 2申请加入 3拒绝", example = "0")
	public Integer rebate;

	@Schema(description = "分佣计算方式", example = "")
	public String rebate_type;

	@Schema(description = "商品状态 onsale 前台可销售，offline_sale前端不展示，instock 不可销售, only_show 前台仅展示", example = "onsale")
	public String approve_status;

	@Schema(description = "审核状态 submitting待提交 approved成功 processing审核中 rejected审核拒绝", example = "")
	public String audit_status;

	@Schema(description = "审核拒绝原因", example = "")
	public String audit_reason;

	@Schema(description = "原价,单位为‘分’", example = "9900")
	public Integer market_price;

	@Schema(description = "商品功能", example = "")
	public String goods_function;

	@Schema(description = "商品系列", example = "")
	public String goods_series;

	@Schema(description = "商品颜色", example = "")
	public String goods_color;

	@Schema(description = "商品品牌", example = "")
	public String goods_brand;

	@Schema(description = "商品是否为默认商品", example = "false")
	public Boolean is_default;

	@Schema(description = "默认商品ID", example = "0")
	public Long default_item_id;

	@Schema(description = "产品ID", example = "1")
	public Long goods_id;

	@Schema(description = "商品是否为单规格", example = "")
	public String nospec;

	@Schema(description = "商品重量", example = "0.0")
	public Double weight;

	@Schema(description = "商品排序", example = "0")
	public Integer sort;

	@Schema(description = "是否为疫情需要登记的商品  1:是 0:否", example = "0")
	public Integer is_epidemic;

	@Schema(description = "运费模板id", example = "0")
	public Integer templates_id;

	@Schema(description = "图片", example = "")
	public String pics;

	@Schema(description = "其他产品资料", example = "")
	public String other_product_materials;

	@Schema(description = "图片是否生成小程序码", example = "")
	public String pics_create_qrcode;

	@Schema(description = "视频类型 local:本地视频 tencent:腾讯视频", example = "")
	public String video_type;

	@Schema(description = "视频", example = "")
	public String videos;

	@Schema(description = "视频封面图", example = "")
	public String video_pic_url;

	@Schema(description = "图文详情", example = "")
	public String intro;

	@Schema(description = "购买协议", example = "")
	public String purchase_agreement;

	@Schema(description = "详情页是否显示规格图片", example = "false")
	public Boolean is_show_specimg;

	@Schema(description = "开启购买协议", example = "false")
	public Boolean enable_agreement;

	@Schema(description = "有效期的类型, DATE_TYPE_FIX_TIME_RANGE:指定日期范围内, DATE_TYPE_FIX_TERM:固定天数后", example = "")
	public String date_type;

	@Schema(description = "有效期开始时间", example = "0")
	public Integer begin_date;

	@Schema(description = "有效期结束时间", example = "0")
	public Integer end_date;

	@Schema(description = "有效期的有效天数", example = "0")
	public Integer fixed_term;

	@Schema(description = "品牌图片", example = "")
	public String brand_logo;

	@Schema(description = "是否积分兑换 true可以 false不可以", example = "false")
	public Boolean is_point;

	@Schema(description = "积分个数", example = "100")
	public Integer point;

	@Schema(description = "店铺id,为0时表示该商品为商城商品，否则为店铺自有商品", example = "0")
	public Integer distributor_id;

	@Schema(description = "商品体积", example = "0.0")
	public Double volume;

	@Schema(description = "商品来源:mall:主商城;distributor:店铺自有;openapi:开放接口;", example = "")
	public String item_source;

	@Schema(description = "品牌id", example = "0")
	public Integer brand_id;

	@Schema(description = "税率, 百分之～/100", example = "0")
	public Integer tax_rate;

	@Schema(description = "跨境税率，百分比，小数点2位", example = "")
	public String crossborder_tax_rate;

	@Schema(description = "分润类型, 默认为0配置分润,1主类目分润,2商品指定分润(比例),3商品指定分润(金额)", example = "0")
	public Integer profit_type;

	@Schema(description = "产地国id", example = "0")
	public Long origincountry_id;

	@Schema(description = "税费策略id", example = "0")
	public Long taxstrategy_id;

	@Schema(description = "计税单位份数", example = "0")
	public Integer taxation_num;

	@Schema(description = "分润金额,单位为分 冗余字段", example = "0")
	public Integer profit_fee;

	@Schema(description = "商品类型，0普通，1跨境商品，可扩展", example = "0")
	public Integer type;

	@Schema(description = "是否支持分润", example = "false")
	public Boolean is_profit;

	@Schema(description = "是否为药品，0否 1是", example = "0")
	public Integer is_medicine;

	@Schema(description = "是否为处方药，0否 1是", example = "0")
	public Integer is_prescription;

	@Schema(description = "created", example = "1700000000")
	public Integer created;

	@Schema(description = "updated", example = "1700000000")
	public Integer updated;

	@Schema(description = "是否为赠品", example = "false")
	public Boolean is_gift;

	@Schema(description = "是否为打包产品", example = "false")
	public Boolean is_package;

	@Schema(description = "tdk详情", example = "")
	public String tdk_content;

	@Schema(description = "供应商id", example = "0")
	public Integer supplier_id;

	@Schema(description = "供应商商品id", example = "0")
	public Integer supplier_item_id;

	@Schema(description = "供应商控制商品是否可售，0不可售，1可售", example = "0")
	public Integer is_market;

	@Schema(description = "产品编号", example = "")
	public String goods_bn;

	@Schema(description = "供应商货号", example = "")
	public String supplier_goods_bn;

	@Schema(description = "商品审核时间", example = "0")
	public Integer audit_date;

	@Schema(description = "起订量", example = "0")
	public Integer start_num;

	@Schema(description = "发货时间，如2，表示2天发货", example = "0")
	public Integer delivery_time;

	@Schema(description = "是否淘宝商品", example = "0")
	public Integer is_taobao;

	@Schema(description = "订单行金额（分；orders_normal_orders_items.total_fee 覆盖写入；订单行查无 → null）", example = "9900")
	public Integer total_fee;

}
