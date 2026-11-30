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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后详情 distributor_info（{@code DistributorRowMaps.toApiRow} 73 键经
 * {@code AftersalesAdminDetailPhpParityApplier.normalizeDistributorInfo}：移除 merchant_name/source_from，
 * 9 个 id 键转字符串（null→"0"），offline_aftersales_distributor_id 空串归 null，review_status 数值→布尔）。
 * distributor_id≤0 或查无店铺时为 {}。
 */
@Schema(name = "AftersalesDetailDistributorInfo", description = "店铺信息（71 键，PHP 对齐后；自营/查无为 {}）")
public class AftersalesDetailDistributorInfoDoc {

	@Schema(description = "（字符串化，null→\"0\"）店铺 id", example = "1")
	public String distributor_id;

	@Schema(description = "（字符串化，null→\"0\"）门店 id", example = "0")
	public String shop_id;

	@Schema(description = "是否店铺", example = "true")
	public Boolean is_distributor;

	@Schema(description = "（字符串化，null→\"0\"）公司 id", example = "1")
	public String company_id;

	@Schema(description = "手机号", example = "13800138000")
	public String mobile;

	@Schema(description = "地址", example = "示例路1号")
	public String address;

	@Schema(description = "门牌号", nullable = true)
	public String house_number;

	@Schema(description = "店铺名称（自营形态唯一键，值「平台自营」）", example = "示例店铺")
	public String name;

	@Schema(description = "名称首字母", example = "")
	public String first_letter;

	@Schema(description = "自动同步商品", example = "false")
	public Boolean auto_sync_goods;

	@Schema(description = "Logo", nullable = true)
	public String logo;

	@Schema(description = "联系电话", example = "0")
	public String contract_phone;

	@Schema(description = "Banner", nullable = true)
	public String banner;

	@Schema(description = "联系人", example = "张三")
	public String contact;

	@Schema(description = "是否有效（字符串）", example = "true")
	public String is_valid;

	@Schema(description = "经度", nullable = true)
	public String lng;

	@Schema(description = "纬度", nullable = true)
	public String lat;

	@Schema(description = "子级数量", example = "0")
	public Integer child_count;

	@Schema(description = "是否默认店", example = "0")
	public Integer is_default;

	@Schema(description = "商品审核", example = "false")
	public Boolean is_audit_goods;

	@Schema(description = "支持自提", example = "false")
	public Boolean is_ziti;

	@Schema(description = "平台门店购", example = "false")
	public Boolean is_platform_store_buy;

	@Schema(description = "区域 id 集合（JSON/逗号串解析；空 null）", nullable = true)
	public Object regions_id;

	@Schema(description = "区域名集合", nullable = true)
	public Object regions;

	@Schema(description = "是否国内", example = "1")
	public Integer is_domestic;

	@Schema(description = "是否直营", example = "1")
	public Integer is_direct_store;

	@Schema(description = "省", example = "北京市")
	public String province;

	@Schema(description = "支持配送", example = "true")
	public Boolean is_delivery;

	@Schema(description = "市", example = "北京市")
	public String city;

	@Schema(description = "区", example = "东城区")
	public String area;

	@Schema(description = "营业时间", nullable = true)
	public String hour;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Long updated;

	@Schema(description = "店铺编码", nullable = true)
	public String shop_code;

	@Schema(description = "企业微信部门 id", example = "0")
	public Integer wechat_work_department_id;

	@Schema(description = "是否主店铺（0 主店）", example = "0")
	public Integer distributor_self;

	@Schema(description = "（字符串化，null→\"0\"）区域权限 id（null/0 → 0）", example = "0")
	public String regionauth_id;

	@Schema(description = "是否营业（字符串）", example = "false")
	public String is_open;

	@Schema(description = "费率（原始整数，未格式化）", nullable = true)
	public Integer rate;

	@Schema(description = "是否达达", example = "false")
	public Boolean is_dada;

	@Schema(description = "业务类型编码", nullable = true)
	public Integer business;

	@Schema(description = "达达店铺已建", example = "false")
	public Boolean dada_shop_create;

	@Schema(description = "闪送店铺已建", example = "false")
	public Boolean shansong_shop_create;

	@Schema(description = "闪送门店 id", nullable = true)
	public Long shansong_store_id;

	@Schema(description = "店铺介绍", nullable = true)
	public String introduce;

	@Schema(description = "（字符串化，null→\"0\"）商户 id", example = "0")
	public String merchant_id;

	@Schema(description = "分销类型", example = "0")
	public Integer distribution_type;

	@Schema(description = "需要街道", example = "false")
	public Boolean is_require_subdistrict;

	@Schema(description = "需要楼栋", example = "false")
	public Boolean is_require_building;

	@Schema(description = "配送距离", example = "0")
	public Integer delivery_distance;

	@Schema(description = "线下售后", example = "0")
	public Integer offline_aftersales;

	@Schema(description = "线下售后自营", example = "0")
	public Integer offline_aftersales_self;

	@Schema(description = "（空串归 null）线下售后店铺 id", nullable = true)
	public String offline_aftersales_distributor_id;

	@Schema(description = "线下售后其他", example = "0")
	public Integer offline_aftersales_other;

	@Schema(description = "商家自配送", example = "false")
	public Boolean is_self_delivery;

	@Schema(description = "配送时效", example = "2")
	public Integer freight_time;

	@Schema(description = "退运费", example = "0")
	public Integer is_refund_freight;

	@Schema(description = "旺店通店铺编号", nullable = true)
	public String wdt_shop_no;

	@Schema(description = "（字符串化，null→\"0\"）旺店通店铺 id", example = "0")
	public String wdt_shop_id;

	@Schema(description = "（字符串化，null→\"0\"）聚水潭店铺 id", example = "0")
	public String jst_shop_id;

	@Schema(description = "（字符串化，null→\"0\"）快阵门店 id", example = "0")
	public String kuaizhen_store_id;

	@Schema(description = "（字符串化，null→\"0\"）开启分账", example = "0")
	public String open_divided;

	@Schema(description = "支付主体", example = "0")
	public Integer payment_subject;

	@Schema(description = "店铺分类 id（null → 0）", example = "0")
	public Long distributor_category_id;

	@Schema(description = "（数值≠0 → true）审核状态", example = "false")
	public Boolean review_status;

	@Schema(description = "关联经销商 id", example = "0")
	public Integer dealer_id;

	@Schema(description = "分账信息 JSON 字符串", nullable = true)
	public String split_ledger_info;

	@Schema(description = "BSPay 分账信息", nullable = true)
	public String bspay_split_ledger_info;

	@Schema(description = "开启导购", example = "false")
	public Boolean is_open_salesman;

	@Schema(description = "展示导购", example = "1")
	public Integer show_salesperson;

	@Schema(description = "固定导购二维码 URL", nullable = true)
	public String fixed_salesperson_qrcode_url;
}
