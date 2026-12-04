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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；distributors 店铺行（formatStoreRow：toApiRow 73 键 + store_address/store_name/phone/distance_show/distance_unit + selfDeliveryRule = 79 键；13 布尔键规范化；rate 字符串化）。
 */
@Schema(name = "CommunityChiefDistributorRow")
public class CommunityChiefDistributorRowDoc {

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long distributor_id;

	@Schema(description = "DB 原值（实体缺省 0L）")
	public Long shop_id;

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object is_distributor;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long company_id;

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

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object auto_sync_goods;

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

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object is_default;

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object is_audit_goods;

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object is_ziti;

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object is_platform_store_buy;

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

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object is_delivery;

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

	@Schema(description = "DB 原值（实体缺省 0L）")
	public Long regionauth_id;

	@Schema(description = "DB 原值（实体缺省 \"false\"）")
	public String is_open;

	@Schema(description = "评分（rate/100 保留 2 位去尾零字符串；0/null → 空串）", nullable = true)
	public Object rate;

	@Schema(description = "达达标记（0/1 int）", nullable = true)
	public Object is_dada;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer business;

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object dada_shop_create;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean shansong_shop_create;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Long shansong_store_id;

	@Schema(description = "DB 原值（可 null）")
	public String introduce;

	@Schema(description = "DB 原值（实体缺省 0L）")
	public Long merchant_id;

	@Schema(description = "DB 原值（可 null）")
	public String merchant_name;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer distribution_type;

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object is_require_subdistrict;

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object is_require_building;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer delivery_distance;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer offline_aftersales;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer offline_aftersales_self;

	@Schema(description = "DB 原值（可 null）")
	public String offline_aftersales_distributor_id;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer offline_aftersales_other;

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object is_self_delivery;

	@Schema(description = "DB 原值（实体缺省 2）")
	public Integer freight_time;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer is_refund_freight;

	@Schema(description = "DB 原值（可 null）")
	public String wdt_shop_no;

	@Schema(description = "DB 原值（实体缺省 0L）")
	public Long wdt_shop_id;

	@Schema(description = "DB 原值（实体缺省 0L）")
	public Long jst_shop_id;

	@Schema(description = "DB 原值（实体缺省 0L）")
	public Long kuaizhen_store_id;

	@Schema(description = "DB 原值（实体缺省 0L）")
	public Long open_divided;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer payment_subject;

	@Schema(description = "DB 原值（实体缺省 0L）")
	public Long distributor_category_id;

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object review_status;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer dealer_id;

	@Schema(description = "DB 原值（可 null）")
	public String split_ledger_info;

	@Schema(description = "DB 原值（可 null）")
	public String bspay_split_ledger_info;

	@Schema(description = "DB 原值（实体缺省 1）")
	public Integer source_from;

	@Schema(description = "布尔化（Number → ==1；Boolean 原值）", nullable = true)
	public Object is_open_salesman;

	@Schema(description = "DB 原值（实体缺省 1）")
	public Integer show_salesperson;

	@Schema(description = "DB 原值（可 null）")
	public String fixed_salesperson_qrcode_url;

	@Schema(description = "地址拼接（直辖市省略市；省+市+区+地址）")
	public String store_address;

	@Schema(description = "= name", nullable = true)
	public Object store_name;

	@Schema(description = "= mobile", nullable = true)
	public Object phone;

	@Schema(description = "缺省空串（本路径无距离计算）")
	public String distance_show;

	@Schema(description = "缺省空串（本路径无距离计算）")
	public String distance_unit;

	@Schema(description = "自配送规则（Redis 设置或默认 {is_open:false,min_amount:0,freight_fee:0,rule:[{selected:false,full:0,freight_fee:0}×2]}）", nullable = true)
	public Object selfDeliveryRule;
}
