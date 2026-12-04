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
 * 仅 OpenAPI 文档；distributor_info 平台自营占位行（distributor_id=0 时；DistributorSelfMetaService.getDistributorSelfSimpleInfo）。
 * 固定 75 键：toApiRow 全键（去 merchant_name/source_from）+ store_name/store_address；regions_id/regions/is_dada/dada_shop_create/shansong_shop_create 恒 null。
 * 存在 distributor_self=1 门店行时 name/logo/shop_code/hour/mobile/contract_phone/contact/store_name/store_address/is_refund_freight/rate 被其格式化值覆盖（rate 变字符串）。
 */
@Schema(name = "AftersalesFrontDistributorSelfInfo")
public class AftersalesFrontDistributorSelfInfoDoc {

	@Schema(description = "平台占位值（self 门店行存在时被其格式化值覆盖）", example = "0")
	public Long distributor_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0L）")
	public Long shop_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 true）")
	public Boolean is_distributor;

	@Schema(description = "平台占位值（self 门店行存在时被其格式化值覆盖）", example = "1")
	public Long company_id;

	@Schema(description = "平台占位值（self 门店行存在时被其格式化值覆盖）", example = "")
	public String mobile;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String address;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String house_number;

	@Schema(description = "平台占位值（self 门店行存在时被其格式化值覆盖）", example = "平台自营")
	public String name;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 \"\"）")
	public String first_letter;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 false）")
	public Boolean auto_sync_goods;

	@Schema(description = "平台占位值（self 门店行存在时被其格式化值覆盖）", example = "")
	public String logo;

	@Schema(description = "平台占位值（self 门店行存在时被其格式化值覆盖）", example = "")
	public String contract_phone;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String banner;

	@Schema(description = "平台占位值（self 门店行存在时被其格式化值覆盖）", example = "")
	public String contact;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 \"true\"）")
	public String is_valid;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String lng;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String lat;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer child_count;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer is_default;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 false）")
	public Boolean is_audit_goods;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 false）")
	public Boolean is_ziti;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 false）")
	public Boolean is_platform_store_buy;

	@Schema(description = "平台占位行恒 null（代码显式置空）", nullable = true)
	public Object regions_id;

	@Schema(description = "平台占位行恒 null（代码显式置空）", nullable = true)
	public Object regions;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 1）")
	public Integer is_domestic;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 1）")
	public Integer is_direct_store;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String province;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 true）")
	public Boolean is_delivery;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String city;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String area;

	@Schema(description = "平台占位值（self 门店行存在时被其格式化值覆盖）", example = "")
	public String hour;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public Long created;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public Long updated;

	@Schema(description = "平台占位值（self 门店行存在时被其格式化值覆盖）", example = "")
	public String shop_code;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer wechat_work_department_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer distributor_self;

	@Schema(description = "自营缺省 0；self 门店行保留 toApiRow 值（0 归一）", example = "0")
	public Long regionauth_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 \"false\"）")
	public String is_open;

	@Schema(description = "**self 门店行存在时为格式化字符串（rate/100 保留 2 位去尾零；0/null → 空串）**；无 self 行时 DB 原值", example = "", nullable = true)
	public Object rate;

	@Schema(description = "平台占位行恒 null（代码显式置空）", nullable = true)
	public Object is_dada;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public Integer business;

	@Schema(description = "平台占位行恒 null（代码显式置空）", nullable = true)
	public Object dada_shop_create;

	@Schema(description = "平台占位行恒 null（代码显式置空）", nullable = true)
	public Object shansong_shop_create;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public Long shansong_store_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String introduce;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0L）")
	public Long merchant_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer distribution_type;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 false）")
	public Boolean is_require_subdistrict;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 false）")
	public Boolean is_require_building;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer delivery_distance;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer offline_aftersales;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer offline_aftersales_self;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String offline_aftersales_distributor_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer offline_aftersales_other;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 false）")
	public Boolean is_self_delivery;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 2）")
	public Integer freight_time;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer is_refund_freight;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String wdt_shop_no;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0L）")
	public Long wdt_shop_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0L）")
	public Long jst_shop_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0L）")
	public Long kuaizhen_store_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0L）")
	public Long open_divided;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer payment_subject;

	@Schema(description = "null → 0", example = "0")
	public Long distributor_category_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 false）")
	public Boolean review_status;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 0）")
	public Integer dealer_id;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String split_ledger_info;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String bspay_split_ledger_info;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 false）")
	public Boolean is_open_salesman;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（实体缺省 1）")
	public Integer show_salesperson;

	@Schema(description = "DB 原值透传（fake 空实体缺省）（无 self 行时 null）")
	public String fixed_salesperson_qrcode_url;

	@Schema(description = "平台占位（self 门店行存在时覆盖：store_name=name；store_address=省市区地址拼接，直辖市省略市）", example = "平台自营")
	public String store_name;

	@Schema(description = "平台占位（self 门店行存在时覆盖：store_name=name；store_address=省市区地址拼接，直辖市省略市）", example = "")
	public String store_address;
}
