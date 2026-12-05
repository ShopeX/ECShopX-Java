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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；is_valid 店铺原始行（selectDistributorRowDynamic SELECT * → distribution_distributor 72 持久化列 snake 原样，Distributor 域类型证据）。
 * 格式化分支（applyFormatStoreInfo）覆写：rate → 字符串、12 个 is_ 开关与 review_status 等 → Boolean、is_dada → 0/1 Integer，并追加 store_address/store_name/phone/selfDeliveryRule；
 * 简单 fallback 分支（getInfoSimple）仅桥接 camel 别名不格式化（rate Integer、mobile/contact 加密原样）。
 */
@Schema(name = "DistributionIsValidRawRow", description = "店铺原始行（72 列，格式化覆写见各字段）")
public class DistributionIsValidRawRowDoc {

	@Schema(description = "店铺 id（总店兜底覆写 0）")
	public Long distributor_id;

	@Schema(description = "is_distributor（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object is_distributor;

	@Schema(description = "company_id")
	public Long company_id;

	@Schema(description = "手机号（**DB 加密原样**；仅尾字段 phone 解密）")
	public String mobile;

	@Schema(description = "address")
	public String address;

	@Schema(description = "house_number")
	public String house_number;

	@Schema(description = "name")
	public String name;

	@Schema(description = "first_letter")
	public String first_letter;

	@Schema(description = "auto_sync_goods（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object auto_sync_goods;

	@Schema(description = "logo")
	public String logo;

	@Schema(description = "contract_phone")
	public String contract_phone;

	@Schema(description = "banner")
	public String banner;

	@Schema(description = "联系人（DB 加密原样）")
	public String contact;

	@Schema(description = "有效状态（字符串 true/false 等）")
	public String is_valid;

	@Schema(description = "lng")
	public String lng;

	@Schema(description = "lat")
	public String lat;

	@Schema(description = "province")
	public String province;

	@Schema(description = "city")
	public String city;

	@Schema(description = "hour")
	public String hour;

	@Schema(description = "area")
	public String area;

	@Schema(description = "区域 id JSON 列（字符串原样）")
	public String regions_id;

	@Schema(description = "is_domestic")
	public Integer is_domestic;

	@Schema(description = "is_direct_store")
	public Integer is_direct_store;

	@Schema(description = "child_count")
	public Integer child_count;

	@Schema(description = "shop_id")
	public Long shop_id;

	@Schema(description = "is_default（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object is_default;

	@Schema(description = "is_audit_goods（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object is_audit_goods;

	@Schema(description = "is_ziti（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object is_ziti;

	@Schema(description = "is_platform_store_buy")
	public Boolean is_platform_store_buy;

	@Schema(description = "is_delivery（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object is_delivery;

	@Schema(description = "is_self_delivery（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object is_self_delivery;

	@Schema(description = "is_open_salesman（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object is_open_salesman;

	@Schema(description = "show_salesperson")
	public Integer show_salesperson;

	@Schema(description = "fixed_salesperson_qrcode_url")
	public String fixed_salesperson_qrcode_url;

	@Schema(description = "区域名 JSON 列（字符串原样）")
	public String regions;

	@Schema(description = "review_status（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object review_status;

	@Schema(description = "source_from")
	public Integer source_from;

	@Schema(description = "dealer_id")
	public Integer dealer_id;

	@Schema(description = "split_ledger_info")
	public String split_ledger_info;

	@Schema(description = "bspay_split_ledger_info")
	public String bspay_split_ledger_info;

	@Schema(description = "created")
	public Long created;

	@Schema(description = "updated")
	public Long updated;

	@Schema(description = "shop_code")
	public String shop_code;

	@Schema(description = "distributor_self")
	public Integer distributor_self;

	@Schema(description = "wechat_work_department_id")
	public Integer wechat_work_department_id;

	@Schema(description = "regionauth_id")
	public Long regionauth_id;

	@Schema(description = "营业状态（字符串）")
	public String is_open;

	@Schema(description = "佣金比例（格式化分支 → /100 两位字符串，0 → 空串；简单 fallback 分支保留原始 Integer）")
	public Object rate;

	@Schema(description = "达达（格式化分支 0/1 Integer；nostores 分支 Boolean；原始 Boolean）")
	public Object is_dada;

	@Schema(description = "business")
	public Integer business;

	@Schema(description = "dada_shop_create（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object dada_shop_create;

	@Schema(description = "shansong_shop_create")
	public Boolean shansong_shop_create;

	@Schema(description = "shansong_store_id")
	public Long shansong_store_id;

	@Schema(description = "introduce")
	public String introduce;

	@Schema(description = "merchant_id")
	public Long merchant_id;

	@Schema(description = "distribution_type")
	public Integer distribution_type;

	@Schema(description = "is_require_subdistrict（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object is_require_subdistrict;

	@Schema(description = "is_require_building（格式化分支归一 Boolean；简单 fallback 分支原始 Boolean/0-1）")
	public Object is_require_building;

	@Schema(description = "delivery_distance")
	public Integer delivery_distance;

	@Schema(description = "offline_aftersales")
	public Integer offline_aftersales;

	@Schema(description = "offline_aftersales_self")
	public Integer offline_aftersales_self;

	@Schema(description = "offline_aftersales_distributor_id")
	public String offline_aftersales_distributor_id;

	@Schema(description = "offline_aftersales_other")
	public Integer offline_aftersales_other;

	@Schema(description = "freight_time")
	public Integer freight_time;

	@Schema(description = "is_refund_freight")
	public Integer is_refund_freight;

	@Schema(description = "wdt_shop_no")
	public String wdt_shop_no;

	@Schema(description = "wdt_shop_id")
	public Long wdt_shop_id;

	@Schema(description = "kuaizhen_store_id")
	public Long kuaizhen_store_id;

	@Schema(description = "分账开关（Long）")
	public Long open_divided;

	@Schema(description = "jst_shop_id")
	public Long jst_shop_id;

	@Schema(description = "payment_subject")
	public Integer payment_subject;

	@Schema(description = "distributor_category_id")
	public Long distributor_category_id;
}
