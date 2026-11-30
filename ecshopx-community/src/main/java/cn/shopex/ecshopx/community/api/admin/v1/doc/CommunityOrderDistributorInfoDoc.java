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
 * 仅 OpenAPI 文档；订单店铺信息（{@code DistributorRowMaps.toApiRow} 73 键；
 * distributor_id>0 查店铺行，否则平台自营元信息（name/store_name=平台自营、空串兜底 + 同构 73 键）；
 * 平台 is_refund_freight=0 时覆盖为 0；自营路径另有 store_name/store_address 2 键）。
 */
@Schema(name = "CommunityOrderDistributorInfo", description = "店铺信息（73 键；自营路径另含 store_name/store_address）")
public class CommunityOrderDistributorInfoDoc {

	@Schema(description = "店铺 id（自营=0）", nullable = true, example = "12")
	public Long distributor_id;

	@Schema(description = "shop_id", nullable = true)
	public Long shop_id;

	@Schema(description = "is_distributor", nullable = true)
	public Boolean is_distributor;

	@Schema(description = "公司 id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "店铺手机号", nullable = true)
	public String mobile;

	@Schema(description = "店铺地址", nullable = true)
	public String address;

	@Schema(description = "house_number", nullable = true)
	public String house_number;

	@Schema(description = "店铺名称（自营=平台自营或自营店名）", nullable = true, example = "示例店铺")
	public String name;

	@Schema(description = "first_letter", nullable = true)
	public String first_letter;

	@Schema(description = "auto_sync_goods", nullable = true)
	public Boolean auto_sync_goods;

	@Schema(description = "店铺 Logo", nullable = true)
	public String logo;

	@Schema(description = "联系电话", nullable = true)
	public String contract_phone;

	@Schema(description = "banner", nullable = true)
	public String banner;

	@Schema(description = "联系人", nullable = true)
	public String contact;

	@Schema(description = "is_valid", nullable = true)
	public String is_valid;

	@Schema(description = "lng", nullable = true)
	public String lng;

	@Schema(description = "lat", nullable = true)
	public String lat;

	@Schema(description = "child_count", nullable = true)
	public Integer child_count;

	@Schema(description = "is_default", nullable = true)
	public Integer is_default;

	@Schema(description = "is_audit_goods", nullable = true)
	public Boolean is_audit_goods;

	@Schema(description = "is_ziti", nullable = true)
	public Boolean is_ziti;

	@Schema(description = "is_platform_store_buy", nullable = true)
	public Boolean is_platform_store_buy;

	@Schema(description = "地区编号集合（JSON 解析回数组；非法原样）", nullable = true)
	public List<Object> regions_id;

	@Schema(description = "地区名称集合（JSON 解析回数组；非法原样）", nullable = true)
	public List<Object> regions;

	@Schema(description = "is_domestic", nullable = true)
	public Integer is_domestic;

	@Schema(description = "is_direct_store", nullable = true)
	public Integer is_direct_store;

	@Schema(description = "省", nullable = true)
	public String province;

	@Schema(description = "is_delivery", nullable = true)
	public Boolean is_delivery;

	@Schema(description = "市", nullable = true)
	public String city;

	@Schema(description = "区", nullable = true)
	public String area;

	@Schema(description = "营业时间", nullable = true)
	public String hour;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Long updated;

	@Schema(description = "店铺编码", nullable = true)
	public String shop_code;

	@Schema(description = "wechat_work_department_id", nullable = true)
	public Integer wechat_work_department_id;

	@Schema(description = "distributor_self", nullable = true)
	public Integer distributor_self;

	@Schema(description = "区域授权 id（null/0 归 0）", nullable = true)
	public Long regionauth_id;

	@Schema(description = "is_open", nullable = true)
	public String is_open;

	@Schema(description = "rate", nullable = true)
	public Integer rate;

	@Schema(description = "is_dada", nullable = true)
	public Boolean is_dada;

	@Schema(description = "business", nullable = true)
	public Integer business;

	@Schema(description = "dada_shop_create", nullable = true)
	public Boolean dada_shop_create;

	@Schema(description = "shansong_shop_create", nullable = true)
	public Boolean shansong_shop_create;

	@Schema(description = "shansong_store_id", nullable = true)
	public Long shansong_store_id;

	@Schema(description = "introduce", nullable = true)
	public String introduce;

	@Schema(description = "merchant_id", nullable = true)
	public Long merchant_id;

	@Schema(description = "商户名称（null 归空串）", nullable = true)
	public String merchant_name;

	@Schema(description = "distribution_type", nullable = true)
	public Integer distribution_type;

	@Schema(description = "is_require_subdistrict", nullable = true)
	public Boolean is_require_subdistrict;

	@Schema(description = "is_require_building", nullable = true)
	public Boolean is_require_building;

	@Schema(description = "delivery_distance", nullable = true)
	public Integer delivery_distance;

	@Schema(description = "offline_aftersales", nullable = true)
	public Integer offline_aftersales;

	@Schema(description = "offline_aftersales_self", nullable = true)
	public Integer offline_aftersales_self;

	@Schema(description = "offline_aftersales_distributor_id", nullable = true)
	public String offline_aftersales_distributor_id;

	@Schema(description = "offline_aftersales_other", nullable = true)
	public Integer offline_aftersales_other;

	@Schema(description = "is_self_delivery", nullable = true)
	public Boolean is_self_delivery;

	@Schema(description = "freight_time", nullable = true)
	public Integer freight_time;

	@Schema(description = "是否退运费（平台设置=0 时强制覆盖 0）", nullable = true)
	public Integer is_refund_freight;

	@Schema(description = "wdt_shop_no", nullable = true)
	public String wdt_shop_no;

	@Schema(description = "wdt_shop_id", nullable = true)
	public Long wdt_shop_id;

	@Schema(description = "jst_shop_id", nullable = true)
	public Long jst_shop_id;

	@Schema(description = "kuaizhen_store_id", nullable = true)
	public Long kuaizhen_store_id;

	@Schema(description = "open_divided", nullable = true)
	public Long open_divided;

	@Schema(description = "payment_subject", nullable = true)
	public Integer payment_subject;

	@Schema(description = "店铺分类 id（null 归 0）", nullable = true)
	public Long distributor_category_id;

	@Schema(description = "review_status", nullable = true)
	public Boolean review_status;

	@Schema(description = "dealer_id", nullable = true)
	public Integer dealer_id;

	@Schema(description = "split_ledger_info", nullable = true)
	public String split_ledger_info;

	@Schema(description = "bspay_split_ledger_info", nullable = true)
	public String bspay_split_ledger_info;

	@Schema(description = "source_from", nullable = true)
	public Integer source_from;

	@Schema(description = "is_open_salesman", nullable = true)
	public Boolean is_open_salesman;

	@Schema(description = "show_salesperson", nullable = true)
	public Integer show_salesperson;

	@Schema(description = "fixed_salesperson_qrcode_url", nullable = true)
	public String fixed_salesperson_qrcode_url;


	@Schema(description = "门店名称（仅自营元信息路径；=name）", example = "平台自营")
	public String store_name;

	@Schema(description = "门店地址（仅自营元信息路径；空串兜底）", example = "")
	public String store_address;
}
