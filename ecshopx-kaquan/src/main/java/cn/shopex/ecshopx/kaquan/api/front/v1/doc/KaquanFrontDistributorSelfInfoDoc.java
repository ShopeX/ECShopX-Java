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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 卡券列表行 distributor_info 平台自营占位（DistributorSelfMetaService.getDistributorSelfSimpleInfo；distributor_id=0 时恒用本形态）。
 * 重建自同源 goods GoodsFrontDistributorSelfInfoDoc（kaquan 无 goods Maven 依赖，加载器经 common port 反向注入）。
 * toApiRow 73 键 − source_from/merchant_name + store_name/store_address = 73 键；regions_id/regions/is_dada/dada_shop_create/shansong_shop_create 置 null；
 * 有自营店（distributor_self=1）时 formatStoreInfoOnly 覆盖 name/logo/shop_code/hour/mobile/contract_phone/contact/store_name/store_address/is_refund_freight。
 * 字段类型证据 Distributor 域；键集与 CompanysDataPassSelfRow 同源（去除其 DataPass 附加 is_center/phone/distance_* 4 键）。
 */
@Schema(name = "KaquanFrontDistributorSelfInfo", description = "平台自营占位信息（73 键；distributor_id=0）")
public class KaquanFrontDistributorSelfInfoDoc {

	@Schema(description = "恒 0（平台总部占位）", nullable = true, example = "0")
	public Long distributor_id;

	@Schema(description = "是否主店铺（占位 null；Boolean）", nullable = true, example = "false")
	public Boolean is_distributor;

	@Schema(description = "门店id", nullable = true, example = "0")
	public Long shop_id;

	@Schema(description = "公司id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "店铺手机号", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "店铺地址", nullable = true, example = "某某路 100 号")
	public String address;

	@Schema(description = "详细地址，门牌号", nullable = true, example = "2 栋 101")
	public String house_number;

	@Schema(description = "门店名（缺省「平台自营」；有自营店时覆盖为其 name）", nullable = true, example = "平台自营")
	public String name;

	@Schema(description = "店铺名称首字母", nullable = true, example = "S")
	public String first_letter;

	@Schema(description = "自动同步总部商品（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean auto_sync_goods;

	@Schema(description = "店铺logo", nullable = true, example = "https://cdn.example.com/images/shop-logo.png")
	public String logo;

	@Schema(description = "其他联系方式", nullable = true, example = "021-00000000")
	public String contract_phone;

	@Schema(description = "店铺banner", nullable = true, example = "https://cdn.example.com/images/shop-banner.png")
	public String banner;

	@Schema(description = "联系人名称", nullable = true, example = "张三")
	public String contact;

	@Schema(description = "店铺是否有效", nullable = true, example = "")
	public String is_valid;

	@Schema(description = "腾讯地图纬度", nullable = true, example = "121.473701")
	public String lng;

	@Schema(description = "腾讯地图经度", nullable = true, example = "31.230416")
	public String lat;

	@Schema(description = "child_count", nullable = true, example = "0")
	public Integer child_count;

	@Schema(description = "门店id（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean is_default;

	@Schema(description = "是否审核店铺商品（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean is_audit_goods;

	@Schema(description = "是否支持自提（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean is_ziti;

	@Schema(description = "是否开启云仓可购买（店务立即购买等）（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean is_platform_store_buy;

	@Schema(description = "恒 null（占位行置空）", nullable = true)
	public Object regions_id;

	@Schema(description = "恒 null（占位行置空）", nullable = true)
	public Object regions;

	@Schema(description = "是否是中国国内门店 1:国内(包含港澳台),2:非国内", nullable = true, example = "0")
	public Integer is_domestic;

	@Schema(description = "是否为直营店 1:直营店,2:非直营店", nullable = true, example = "0")
	public Integer is_direct_store;

	@Schema(description = "province", nullable = true, example = "上海市")
	public String province;

	@Schema(description = "是否支持配送（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean is_delivery;

	@Schema(description = "city", nullable = true, example = "上海市")
	public String city;

	@Schema(description = "area", nullable = true, example = "浦东新区")
	public String area;

	@Schema(description = "营业时间", nullable = true, example = "09:00-21:00")
	public String hour;

	@Schema(description = "created", nullable = true, example = "1700000000")
	public Long created;

	@Schema(description = "updated", nullable = true, example = "1700086400")
	public Long updated;

	@Schema(description = "店铺号", nullable = true, example = "SH001")
	public String shop_code;

	@Schema(description = "企业微信的部门ID", nullable = true, example = "1")
	public Integer wechat_work_department_id;

	@Schema(description = "是否是总店配置", nullable = true, example = "0")
	public Integer distributor_self;

	@Schema(description = "区域id", nullable = true, example = "0")
	public Long regionauth_id;

	@Schema(description = "是否开启分账", nullable = true, example = "")
	public String is_open;

	@Schema(description = "分佣比例（库值/100 保留 2 位小数字符串；0/非法为空串）", nullable = true, example = "8.5")
	public String rate;

	@Schema(description = "恒 null（占位行置空）", nullable = true)
	public Object is_dada;

	@Schema(description = "* 业务类型(食品小吃-1,饮料-2,鲜花绿植-3,文印票务-8,便利店-9,水果生鲜-13,同城电商-19,      * 医药-20,蛋糕-21,酒品-24,小商品市场-25,服装-26,汽修零配-27,数码家电-28,小龙虾-29,个人-50,火锅-51,      * 个护美妆-53、母婴-55,家居家纺-57,手机-59,家装-61,其他-5)", nullable = true, example = "0")
	public Integer business;

	@Schema(description = "恒 null（占位行置空）", nullable = true)
	public Object dada_shop_create;

	@Schema(description = "恒 null（占位行置空）", nullable = true)
	public Object shansong_shop_create;

	@Schema(description = "闪送店铺ID", nullable = true, example = "0")
	public Long shansong_store_id;

	@Schema(description = "店铺介绍", nullable = true, example = "门店简介")
	public String introduce;

	@Schema(description = "商户id", nullable = true, example = "0")
	public Long merchant_id;

	@Schema(description = "店铺类型:0:自营,1:加盟", nullable = true, example = "0")
	public Integer distribution_type;

	@Schema(description = "下单是否需要选择街道社区（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean is_require_subdistrict;

	@Schema(description = "下单是否需要填写楼栋门牌号（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean is_require_building;

	@Schema(description = "配送距离", nullable = true, example = "5")
	public Integer delivery_distance;

	@Schema(description = "本店订单到店售后", nullable = true, example = "0")
	public Integer offline_aftersales;

	@Schema(description = "退货到本店退货点", nullable = true, example = "0")
	public Integer offline_aftersales_self;

	@Schema(description = "本店订单到其他店铺售后", nullable = true, example = "")
	public String offline_aftersales_distributor_id;

	@Schema(description = "其他店铺订单到本店售后", nullable = true, example = "0")
	public Integer offline_aftersales_other;

	@Schema(description = "是否支持自配送（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean is_self_delivery;

	@Schema(description = "自配送预计需要的时间（小时）", nullable = true, example = "0")
	public Integer freight_time;

	@Schema(description = "退款退货可退运费 1是 0否", nullable = true, example = "0")
	public Integer is_refund_freight;

	@Schema(description = "旺店通门店编号", nullable = true, example = "")
	public String wdt_shop_no;

	@Schema(description = "旺店通门店ID", nullable = true, example = "0")
	public Long wdt_shop_id;

	@Schema(description = "聚水潭店铺编号", nullable = true, example = "0")
	public Long jst_shop_id;

	@Schema(description = "kuaizhen580门店ID", nullable = true, example = "0")
	public Long kuaizhen_store_id;

	@Schema(description = "是否开启店铺隔离", nullable = true, example = "0")
	public Long open_divided;

	@Schema(description = "收款主体，0=平台，1=店铺", nullable = true, example = "0")
	public Integer payment_subject;

	@Schema(description = "店铺分类id", nullable = true, example = "0")
	public Long distributor_category_id;

	@Schema(description = "入驻审核状态，0未审核，1已审核（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean review_status;

	@Schema(description = "经销商ID", nullable = true, example = "0")
	public Integer dealer_id;

	@Schema(description = "分账信息", nullable = true, example = "")
	public String split_ledger_info;

	@Schema(description = "斗拱分账信息", nullable = true, example = "")
	public String bspay_split_ledger_info;

	@Schema(description = "是否开启业务员（数值 1/true 归一为布尔）", nullable = true, example = "false")
	public Boolean is_open_salesman;

	@Schema(description = "是否展示导购 0:不展示 1:展示固定URL 2:展示归属导购", nullable = true, example = "0")
	public Integer show_salesperson;

	@Schema(description = "导购固定码URL", nullable = true, example = "")
	public String fixed_salesperson_qrcode_url;

	@Schema(description = "store_address", nullable = true, example = "上海市浦东新区某某路 100 号")
	public String store_address;

	@Schema(description = "门店展示名（缺省「平台自营」；有自营店时覆盖）", nullable = true, example = "平台自营")
	public String store_name;
}
