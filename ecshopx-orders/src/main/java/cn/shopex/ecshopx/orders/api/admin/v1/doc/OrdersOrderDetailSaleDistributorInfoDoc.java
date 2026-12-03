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

import cn.shopex.ecshopx.companys.api.admin.v1.doc.CompanysOperatorGetInfoStoreRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；销售导购店铺信息（orderInfo.sale_salesman_distributor_info，**77 键**）。
 * 证据：AdminOrderDetailService:179-189 —— sale_salesman_distributor_id>0 →
 * AdminOrderDetailDistributionSupportPortImpl.getDistributorInfoFormatted:61-68 →
 * DistributorIsValidCoreQueryService.getInfo:46-75（**SELECT * FROM distribution_distributor 原始行 73 列**，
 * DistributorMapper.xml:53-59；distance 为 @MpField(exist=false) 非表列；ensureSnakeCaseCoreKeys 仅补别名）
 * + applyFormatStoreInfo:158-202（store_address/store_name/phone/rate 字符串/selfDeliveryRule 追加；
 * is_ziti/is_delivery/is_open_salesman/is_default/is_self_delivery/auto_sync_goods/is_audit_goods/is_distributor/
 * review_status/dada_shop_create/is_require_subdistrict/is_require_building 布尔化；is_dada→int）。
 * **与 distributor_info（toApiRow 路径）不同**：regions_id/regions 为存储字符串原样（不做 JSON 解码）。
 * parity normalizeSaleSalesmanDistributorInfo:466-487：company_id/shop_id/merchant_id/regionauth_id/wdt_shop_id/
 * jst_shop_id/kuaizhen_store_id/open_divided 8 键字符串化（null→"0"）；review_status 强制 Boolean。
 * 无导购店铺（id≤0）或查无 → **[]**（空数组替代空 map）。
 */
@Schema(
		name = "OrdersOrderDetailSaleDistributorInfo",
		description = "销售导购店铺信息（formatted 原始行 77 键；id≤0/查无时本键为 []）")
public class OrdersOrderDetailSaleDistributorInfoDoc {

	@Schema(description = "店铺 ID（原始 Long，不在 8 键字符串化集合）", example = "12")
	public Long distributor_id;

	@Schema(description = "是否分销商（formatted 布尔化）", example = "true")
	public Boolean is_distributor;

	@Schema(description = "公司 ID（**parity 字符串化**）", example = "1")
	public String company_id;

	@Schema(description = "店铺手机号", example = "13800000000")
	public String mobile;

	@Schema(description = "店铺地址", example = "示例路 1 号")
	public String address;

	@Schema(description = "门牌号", example = "")
	public String house_number;

	@Schema(description = "店铺名称", example = "示例店铺")
	public String name;

	@Schema(description = "名称首字母", example = "")
	public String first_letter;

	@Schema(description = "自动同步商品（formatted 布尔化）", example = "false")
	public Boolean auto_sync_goods;

	@Schema(description = "店铺 Logo", example = "")
	public String logo;

	@Schema(description = "联系电话", example = "13800000000")
	public String contract_phone;

	@Schema(description = "banner", example = "")
	public String banner;

	@Schema(description = "联系人", example = "")
	public String contact;

	@Schema(description = "是否有效（存储字符串原样）", example = "true")
	public String is_valid;

	@Schema(description = "经度", example = "121.47")
	public String lng;

	@Schema(description = "纬度", example = "31.23")
	public String lat;

	@Schema(description = "省", example = "上海市")
	public String province;

	@Schema(description = "市", example = "上海市")
	public String city;

	@Schema(description = "营业时间", example = "")
	public String hour;

	@Schema(description = "区", example = "浦东新区")
	public String area;

	@Schema(description = "地区编号集合（**存储字符串原样**，不做 JSON 解码）", example = "[]")
	public String regions_id;

	@Schema(description = "是否国内", example = "1")
	public Integer is_domestic;

	@Schema(description = "是否直营", example = "1")
	public Integer is_direct_store;

	@Schema(description = "子店数量", example = "0")
	public Integer child_count;

	@Schema(description = "门店 ID（**parity 字符串化**）", example = "0")
	public String shop_id;

	@Schema(description = "是否默认店（formatted 布尔化）", example = "false")
	public Boolean is_default;

	@Schema(description = "是否审核商品（formatted 布尔化）", example = "false")
	public Boolean is_audit_goods;

	@Schema(description = "是否自提（formatted 布尔化）", example = "false")
	public Boolean is_ziti;

	@Schema(description = "是否平台门店购（原始列透传）", example = "false")
	public Boolean is_platform_store_buy;

	@Schema(description = "是否快递配送（formatted 布尔化）", example = "true")
	public Boolean is_delivery;

	@Schema(description = "是否自配送（formatted 布尔化）", example = "false")
	public Boolean is_self_delivery;

	@Schema(description = "是否开启导购（formatted 布尔化）", example = "false")
	public Boolean is_open_salesman;

	@Schema(description = "展示导购", example = "1")
	public Integer show_salesperson;

	@Schema(description = "固定导购二维码 URL", example = "")
	public String fixed_salesperson_qrcode_url;

	@Schema(description = "地区名称集合（**存储字符串原样**，不做 JSON 解码）", example = "[]")
	public String regions;

	@Schema(description = "审核状态（formatted 布尔化 + parity 强制 Boolean）", example = "false")
	public Boolean review_status;

	@Schema(description = "来源", example = "1")
	public Integer source_from;

	@Schema(description = "经销商 ID", example = "0")
	public Integer dealer_id;

	@Schema(description = "分账信息（存储原样）", example = "")
	public String split_ledger_info;

	@Schema(description = "bspay 分账信息（存储原样）", example = "")
	public String bspay_split_ledger_info;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Long updated;

	@Schema(description = "店铺编码", example = "")
	public String shop_code;

	@Schema(description = "是否平台自营店", example = "0")
	public Integer distributor_self;

	@Schema(description = "企业微信部门 ID", example = "0")
	public Integer wechat_work_department_id;

	@Schema(description = "区域授权 ID（**parity 字符串化**）", example = "0")
	public String regionauth_id;

	@Schema(description = "是否营业（存储字符串原样）", example = "false")
	public String is_open;

	@Schema(description = "费率（**formatted 字符串**：rate/100 两位小数或空串）", example = "0.05")
	public String rate;

	@Schema(description = "是否达达（formatted toIntLoose → int）", example = "0")
	public Integer is_dada;

	@Schema(description = "业务类型", example = "0")
	public Integer business;

	@Schema(description = "达达店已创建（formatted 布尔化）", example = "false")
	public Boolean dada_shop_create;

	@Schema(description = "闪送店已创建（formatted 布尔化）", example = "false")
	public Boolean shansong_shop_create;

	@Schema(description = "闪送门店 ID", example = "0")
	public Long shansong_store_id;

	@Schema(description = "店铺介绍", example = "")
	public String introduce;

	@Schema(description = "商户 ID（**parity 字符串化**）", example = "0")
	public String merchant_id;

	@Schema(description = "分销类型", example = "0")
	public Integer distribution_type;

	@Schema(description = "是否要求街道（formatted 布尔化）", example = "false")
	public Boolean is_require_subdistrict;

	@Schema(description = "是否要求楼栋（formatted 布尔化）", example = "false")
	public Boolean is_require_building;

	@Schema(description = "配送距离", example = "0")
	public Integer delivery_distance;

	@Schema(description = "线下售后", example = "0")
	public Integer offline_aftersales;

	@Schema(description = "线下售后自营", example = "0")
	public Integer offline_aftersales_self;

	@Schema(description = "线下售后店铺 ID", example = "")
	public String offline_aftersales_distributor_id;

	@Schema(description = "线下售后其他", example = "0")
	public Integer offline_aftersales_other;

	@Schema(description = "运费时效", example = "2")
	public Integer freight_time;

	@Schema(description = "是否退运费（原始列；平台覆盖仅作用于 distributor_info，不作用本键）", example = "0")
	public Integer is_refund_freight;

	@Schema(description = "旺店通店铺编号", example = "")
	public String wdt_shop_no;

	@Schema(description = "旺店通店铺 ID（**parity 字符串化**）", example = "0")
	public String wdt_shop_id;

	@Schema(description = "快诊门店 ID（**parity 字符串化**）", example = "0")
	public String kuaizhen_store_id;

	@Schema(description = "开放分账（**parity 字符串化**）", example = "0")
	public String open_divided;

	@Schema(description = "聚水潭店铺 ID（**parity 字符串化**）", example = "0")
	public String jst_shop_id;

	@Schema(description = "支付主体", example = "0")
	public Integer payment_subject;

	@Schema(description = "店铺分类 ID", example = "0")
	public Long distributor_category_id;

	@Schema(description = "商户名称", example = "")
	public String merchant_name;

	@Schema(description = "门店名称（formatted=name）", example = "示例店铺")
	public String store_name;

	@Schema(description = "门店地址（formatted：直辖市 省+区+地址，其余 省+市+区+地址）", example = "上海市浦东新区示例路 1 号")
	public String store_address;

	@Schema(description = "联系电话（formatted=mobile）", example = "13800000000")
	public String phone;

	@Schema(
			description = "自配送规则（SelfDeliverySettingReadService.getSetting：Redis 配置 JSON 透传〔键集运行时决定〕"
					+ "或默认模板 {is_open:false,min_amount:0,freight_fee:0,rule:[{selected:false,full:0,freight_fee:0}×2]}；"
					+ "见 CompanysOperatorGetInfoSelfDeliveryRule）")
	public CompanysOperatorGetInfoStoreRowDoc.CompanysOperatorGetInfoSelfDeliveryRuleDoc selfDeliveryRule;
}
