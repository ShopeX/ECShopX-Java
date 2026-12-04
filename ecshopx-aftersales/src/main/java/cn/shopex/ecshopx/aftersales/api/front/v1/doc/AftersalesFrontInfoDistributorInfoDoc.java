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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；distributor_info（distributor_id>0 命中门店 → DistributorRowMaps.toApiRow 73 键 − parity 移除 merchant_name/source_from = 71 键；9 ID 键字符串化；offline_aftersales_distributor_id 空串→null；review_status 数字→bool）。未命中 → {}。
 */
@Schema(name = "AftersalesFrontInfoDistributorInfo")
public class AftersalesFrontInfoDistributorInfoDoc {

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String distributor_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String shop_id;

	@Schema(description = "DB 原值（实体缺省 true）")
	public Boolean is_distributor;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String company_id;

	@Schema(description = "DB 原值（可 null）")
	public String mobile;

	@Schema(description = "DB 原值（可 null）")
	public String address;

	@Schema(description = "DB 原值（可 null）")
	public String house_number;

	@Schema(description = "DB 原值（可 null）")
	public String name;

	@Schema(description = "DB 原值（实体缺省 \"\"）")
	public String first_letter;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean auto_sync_goods;

	@Schema(description = "DB 原值（可 null）")
	public String logo;

	@Schema(description = "DB 原值（实体缺省 \"0\"）")
	public String contract_phone;

	@Schema(description = "DB 原值（可 null）")
	public String banner;

	@Schema(description = "DB 原值（可 null）")
	public String contact;

	@Schema(description = "DB 原值（实体缺省 \"true\"）")
	public String is_valid;

	@Schema(description = "DB 原值（可 null）")
	public String lng;

	@Schema(description = "DB 原值（可 null）")
	public String lat;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer child_count;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer is_default;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean is_audit_goods;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean is_ziti;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean is_platform_store_buy;

	@Schema(description = "区域（JSON 数组解析；逗号串拆分；空白 → null）", nullable = true)
	public Object regions_id;

	@Schema(description = "区域（JSON 数组解析；逗号串拆分；空白 → null）", nullable = true)
	public Object regions;

	@Schema(description = "DB 原值（实体缺省 1）")
	public Integer is_domestic;

	@Schema(description = "DB 原值（实体缺省 1）")
	public Integer is_direct_store;

	@Schema(description = "DB 原值（可 null）")
	public String province;

	@Schema(description = "DB 原值（实体缺省 true）")
	public Boolean is_delivery;

	@Schema(description = "DB 原值（可 null）")
	public String city;

	@Schema(description = "DB 原值（可 null）")
	public String area;

	@Schema(description = "DB 原值（可 null）")
	public String hour;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long created;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long updated;

	@Schema(description = "DB 原值（可 null）")
	public String shop_code;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer wechat_work_department_id;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer distributor_self;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String regionauth_id;

	@Schema(description = "DB 原值（实体缺省 \"false\"）")
	public String is_open;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer rate;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean is_dada;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer business;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean dada_shop_create;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean shansong_shop_create;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long shansong_store_id;

	@Schema(description = "DB 原值（可 null）")
	public String introduce;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String merchant_id;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer distribution_type;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean is_require_subdistrict;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean is_require_building;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer delivery_distance;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer offline_aftersales;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer offline_aftersales_self;

	@Schema(description = "线下售后门店 id（空串 → null）", nullable = true)
	public Object offline_aftersales_distributor_id;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer offline_aftersales_other;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean is_self_delivery;

	@Schema(description = "DB 原值（实体缺省 2）")
	public Integer freight_time;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer is_refund_freight;

	@Schema(description = "DB 原值（可 null）")
	public String wdt_shop_no;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String wdt_shop_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String jst_shop_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String kuaizhen_store_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String open_divided;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer payment_subject;

	@Schema(description = "null/0 → 0")
	public Long distributor_category_id;

	@Schema(description = "审核状态（Number → bool ≠0；其他原值）", nullable = true)
	public Object review_status;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer dealer_id;

	@Schema(description = "DB 原值（可 null）")
	public String split_ledger_info;

	@Schema(description = "DB 原值（可 null）")
	public String bspay_split_ledger_info;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean is_open_salesman;

	@Schema(description = "DB 原值（实体缺省 1）")
	public Integer show_salesperson;

	@Schema(description = "DB 原值（可 null）")
	public String fixed_salesperson_qrcode_url;

}
