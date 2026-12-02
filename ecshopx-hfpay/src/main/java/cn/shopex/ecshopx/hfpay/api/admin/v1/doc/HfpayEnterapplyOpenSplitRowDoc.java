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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺分账开关成功行（{@code DistributorRowMaps.toApiRow(refreshed)} 73 键，distribution_distributor 更新后重查）。
 * 证据：{@code DistributorUpdateService.performUpdateAndEvents} → toApiRow；本端点仅 is_open 列被更新（其余为店铺现值）。
 * regions_id/regions 经 decodeJsonList（JSON 数组 → List；逗号串 → 字符串数组；单值 → [值]；空 → null；非法 JSON → 原串）。
 * regionauth_id null/0 → 0；distributor_category_id null → 0；merchant_name null → ""。
 */
@Schema(name = "HfpayEnterapplyOpenSplitRow", description = "更新后店铺 API 行（toApiRow 73 键；本端点仅 is_open 变化）")
public class HfpayEnterapplyOpenSplitRowDoc {

	@Schema(description = "店铺 ID", example = "1")
	public Long distributor_id;

	@Schema(description = "门店 ID", example = "0")
	public Long shop_id;

	@Schema(description = "是否分销商", example = "true")
	public Boolean is_distributor;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "手机号（可 null）", nullable = true)
	public String mobile;

	@Schema(description = "地址（可 null）", nullable = true)
	public String address;

	@Schema(description = "门牌号（可 null）", nullable = true)
	public String house_number;

	@Schema(description = "店铺名（可 null）", nullable = true)
	public String name;

	@Schema(description = "首字母（缺省 \"\"）", example = "")
	public String first_letter;

	@Schema(description = "自动同步商品", example = "false")
	public Boolean auto_sync_goods;

	@Schema(description = "Logo（可 null）", nullable = true)
	public String logo;

	@Schema(description = "联系电话（缺省 \"0\"）", example = "0")
	public String contract_phone;

	@Schema(description = "Banner（可 null）", nullable = true)
	public String banner;

	@Schema(description = "联系人（可 null）", nullable = true)
	public String contact;

	@Schema(description = "有效状态（缺省 \"true\"；delete 已删除）", example = "true")
	public String is_valid;

	@Schema(description = "经度（可 null）", nullable = true)
	public String lng;

	@Schema(description = "纬度（可 null）", nullable = true)
	public String lat;

	@Schema(description = "子店铺数（缺省 0）", example = "0")
	public Integer child_count;

	@Schema(description = "是否默认店铺（缺省 0）", example = "0")
	public Integer is_default;

	@Schema(description = "是否审核商品", example = "false")
	public Boolean is_audit_goods;

	@Schema(description = "是否自提", example = "false")
	public Boolean is_ziti;

	@Schema(description = "是否平台仓购买（保存能力已下线，返回现值）", example = "false")
	public Boolean is_platform_store_buy;

	@Schema(description = "产地地区 ID（JSON 数组/逗号串解码；空 null；可 null）", nullable = true)
	public Object regions_id;

	@Schema(description = "产地地区（同上解码规则；可 null）", nullable = true)
	public Object regions;

	@Schema(description = "是否国产（缺省 1）", example = "1")
	public Integer is_domestic;

	@Schema(description = "是否直营（缺省 1）", example = "1")
	public Integer is_direct_store;

	@Schema(description = "省（可 null）", nullable = true)
	public String province;

	@Schema(description = "是否配送", example = "true")
	public Boolean is_delivery;

	@Schema(description = "市（可 null）", nullable = true)
	public String city;

	@Schema(description = "区（可 null）", nullable = true)
	public String area;

	@Schema(description = "营业时间（可 null）", nullable = true)
	public String hour;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000", nullable = true)
	public Long created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700000000", nullable = true)
	public Long updated;

	@Schema(description = "店铺编码（可 null）", nullable = true)
	public String shop_code;

	@Schema(description = "企业微信部门 ID（缺省 0）", example = "0")
	public Integer wechat_work_department_id;

	@Schema(description = "自营标记（缺省 0）", example = "0")
	public Integer distributor_self;

	@Schema(description = "区域授权 ID（null/0 → 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "分账开关（本端点更新列；字符串 \"true\"/\"false\"，缺省 \"false\"）", example = "true")
	public String is_open;

	@Schema(description = "平台服务费率（可 null）", nullable = true)
	public Integer rate;

	@Schema(description = "是否达达", example = "false")
	public Boolean is_dada;

	@Schema(description = "业务类型（可 null）", nullable = true)
	public Integer business;

	@Schema(description = "达达店铺已创建", example = "false")
	public Boolean dada_shop_create;

	@Schema(description = "闪送店铺已创建", example = "false")
	public Boolean shansong_shop_create;

	@Schema(description = "闪送门店 ID（可 null）", nullable = true)
	public Long shansong_store_id;

	@Schema(description = "介绍（可 null）", nullable = true)
	public String introduce;

	@Schema(description = "商户 ID（缺省 0）", example = "0")
	public Long merchant_id;

	@Schema(description = "商户名（null → \"\"）", example = "")
	public String merchant_name;

	@Schema(description = "分销类型（缺省 0）", example = "0")
	public Integer distribution_type;

	@Schema(description = "是否要求街道", example = "false")
	public Boolean is_require_subdistrict;

	@Schema(description = "是否要求楼栋", example = "false")
	public Boolean is_require_building;

	@Schema(description = "配送距离（缺省 0）", example = "0")
	public Integer delivery_distance;

	@Schema(description = "线下售后（缺省 0）", example = "0")
	public Integer offline_aftersales;

	@Schema(description = "线下售后自营（缺省 0）", example = "0")
	public Integer offline_aftersales_self;

	@Schema(description = "线下售后店铺 ID 串（可 null）", nullable = true)
	public String offline_aftersales_distributor_id;

	@Schema(description = "线下售后其他（缺省 0）", example = "0")
	public Integer offline_aftersales_other;

	@Schema(description = "是否自配送", example = "false")
	public Boolean is_self_delivery;

	@Schema(description = "运费时效（缺省 2）", example = "2")
	public Integer freight_time;

	@Schema(description = "是否退运费（缺省 0）", example = "0")
	public Integer is_refund_freight;

	@Schema(description = "旺店通门店编号（可 null）", nullable = true)
	public String wdt_shop_no;

	@Schema(description = "旺店通门店 ID（缺省 0）", example = "0")
	public Long wdt_shop_id;

	@Schema(description = "聚水潭店铺 ID（缺省 0）", example = "0")
	public Long jst_shop_id;

	@Schema(description = "快阵门店 ID（缺省 0）", example = "0")
	public Long kuaizhen_store_id;

	@Schema(description = "分账开通标记（缺省 0）", example = "0")
	public Long open_divided;

	@Schema(description = "支付主体（缺省 0）", example = "0")
	public Integer payment_subject;

	@Schema(description = "店铺分类 ID（null → 0）", example = "0")
	public Long distributor_category_id;

	@Schema(description = "审核状态", example = "false")
	public Boolean review_status;

	@Schema(description = "经销商 ID（缺省 0）", example = "0")
	public Integer dealer_id;

	@Schema(description = "汇付分账信息（可 null）", nullable = true)
	public String split_ledger_info;

	@Schema(description = "BSPay 分账信息（可 null）", nullable = true)
	public String bspay_split_ledger_info;

	@Schema(description = "来源（缺省 1）", example = "1")
	public Integer source_from;

	@Schema(description = "是否开启业务员", example = "false")
	public Boolean is_open_salesman;

	@Schema(description = "展示业务员（缺省 1）", example = "1")
	public Integer show_salesperson;

	@Schema(description = "固定业务员二维码 URL（可 null）", nullable = true)
	public String fixed_salesperson_qrcode_url;
}