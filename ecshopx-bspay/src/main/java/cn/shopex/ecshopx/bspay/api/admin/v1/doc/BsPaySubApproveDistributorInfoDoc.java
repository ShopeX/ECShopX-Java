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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺详情（distributor_info），对应
 * {@code DistributorRowMaps.toApiRow}（77 键）+ {@code DistributorListRowFormatService}
 * 派生（store_address/store_name/phone/rate 格式化/布尔归一/distance_*）+
 * {@code BsPaySubUserSubApproveInfoService} 追加（business_list/company_dada_open/qqmapimg/merchant_info/dealer_info，regionauth_id 未设置归空串）。
 */
@Schema(
		name = "BsPaySubApproveDistributorInfo",
		description = "店铺详情（distribution_distributor 全列 + 派生键；apply_type=distributor 才出现）")
public class BsPaySubApproveDistributorInfoDoc {

	@Schema(description = "店铺 id（主店铺形态归 0）", example = "1")
	public Long distributor_id;

	@Schema(description = "门店 id", example = "0")
	public Long shop_id;

	@Schema(description = "是否店铺（布尔归一）", example = "true")
	public Boolean is_distributor;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "手机号（屏蔽态脱敏）", example = "13800138000")
	public String mobile;

	@Schema(description = "地址", example = "示例路1号")
	public String address;

	@Schema(description = "门牌号", nullable = true)
	public String house_number;

	@Schema(description = "店铺名称", example = "示例店铺")
	public String name;

	@Schema(description = "名称首字母", example = "")
	public String first_letter;

	@Schema(description = "自动同步商品（布尔归一）", example = "false")
	public Boolean auto_sync_goods;

	@Schema(description = "Logo", nullable = true)
	public String logo;

	@Schema(description = "联系电话", example = "0")
	public String contract_phone;

	@Schema(description = "Banner", nullable = true)
	public String banner;

	@Schema(description = "联系人", example = "张三")
	public String contact;

	@Schema(description = "是否有效（字符串 true/false）", example = "true")
	public String is_valid;

	@Schema(description = "经度", nullable = true, example = "116.397513")
	public String lng;

	@Schema(description = "纬度", nullable = true, example = "39.908739")
	public String lat;

	@Schema(description = "子级数量", example = "0")
	public Integer child_count;

	@Schema(description = "是否默认店（布尔归一）", example = "false")
	public Boolean is_default;

	@Schema(description = "商品审核（布尔归一）", example = "false")
	public Boolean is_audit_goods;

	@Schema(description = "支持自提（布尔归一）", example = "true")
	public Boolean is_ziti;

	@Schema(description = "平台门店购（布尔归一）", example = "false")
	public Boolean is_platform_store_buy;

	@Schema(description = "区域 id 集合（JSON/逗号串解析为数组；空为 null）", nullable = true)
	public Object regions_id;

	@Schema(description = "区域名集合（同上解析）", nullable = true)
	public Object regions;

	@Schema(description = "是否国内", example = "1")
	public Integer is_domestic;

	@Schema(description = "是否直营", example = "1")
	public Integer is_direct_store;

	@Schema(description = "省", example = "北京市")
	public String province;

	@Schema(description = "支持配送（布尔归一）", example = "true")
	public Boolean is_delivery;

	@Schema(description = "市", example = "北京市")
	public String city;

	@Schema(description = "区", example = "东城区")
	public String area;

	@Schema(description = "营业时间", example = "09:00-21:00")
	public String hour;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Long updated;

	@Schema(description = "店铺编码", nullable = true)
	public String shop_code;

	@Schema(description = "企业微信部门 id", example = "0")
	public Integer wechat_work_department_id;

	@Schema(description = "是否主店铺（0 主店）", example = "0")
	public Integer distributor_self;

	@Schema(description = "区域权限 id（null/0 → \"\"）", example = "")
	public Object regionauth_id;

	@Schema(description = "是否营业（字符串 true/false）", example = "false")
	public String is_open;

	@Schema(description = "费率（非 0 时 /100 两位小数去尾零字符串；0/空为 \"\"）", example = "")
	public String rate;

	@Schema(description = "是否达达（0/1）", example = "0")
	public Integer is_dada;

	@Schema(description = "业务类型编码（business_list 键）", nullable = true, example = "1")
	public Integer business;

	@Schema(description = "达达店铺已建（布尔归一）", example = "false")
	public Boolean dada_shop_create;

	@Schema(description = "闪送店铺已建（布尔归一）", example = "false")
	public Boolean shansong_shop_create;

	@Schema(description = "闪送门店 id", nullable = true)
	public Long shansong_store_id;

	@Schema(description = "店铺介绍", nullable = true)
	public String introduce;

	@Schema(description = "商户 id", example = "0")
	public Long merchant_id;

	@Schema(description = "商户名称（null → 空串）", example = "")
	public String merchant_name;

	@Schema(description = "分销类型", example = "0")
	public Integer distribution_type;

	@Schema(description = "需要街道（布尔归一）", example = "false")
	public Boolean is_require_subdistrict;

	@Schema(description = "需要楼栋（布尔归一）", example = "false")
	public Boolean is_require_building;

	@Schema(description = "配送距离", example = "0")
	public Integer delivery_distance;

	@Schema(description = "线下售后", example = "0")
	public Integer offline_aftersales;

	@Schema(description = "线下售后自营", example = "0")
	public Integer offline_aftersales_self;

	@Schema(description = "线下售后店铺 id", nullable = true)
	public String offline_aftersales_distributor_id;

	@Schema(description = "线下售后其他", example = "0")
	public Integer offline_aftersales_other;

	@Schema(description = "商家自配送（布尔归一）", example = "false")
	public Boolean is_self_delivery;

	@Schema(description = "配送时效", example = "2")
	public Integer freight_time;

	@Schema(description = "退运费", example = "0")
	public Integer is_refund_freight;

	@Schema(description = "旺店通店铺编号", nullable = true)
	public String wdt_shop_no;

	@Schema(description = "旺店通店铺 id", example = "0")
	public Long wdt_shop_id;

	@Schema(description = "聚水潭店铺 id", example = "0")
	public Long jst_shop_id;

	@Schema(description = "快阵门店 id", example = "0")
	public Long kuaizhen_store_id;

	@Schema(description = "开启分账", example = "0")
	public Long open_divided;

	@Schema(description = "支付主体", example = "0")
	public Integer payment_subject;

	@Schema(description = "店铺分类 id（null → 0）", example = "0")
	public Long distributor_category_id;

	@Schema(description = "审核状态（布尔归一）", example = "false")
	public Boolean review_status;

	@Schema(description = "关联经销商 id（0 未关联）", example = "0")
	public Integer dealer_id;

	@Schema(description = "分账信息（JSON 字符串原样/null）", nullable = true)
	public String split_ledger_info;

	@Schema(description = "BSPay 分账信息（原样/null）", nullable = true)
	public String bspay_split_ledger_info;

	@Schema(description = "来源", example = "1")
	public Integer source_from;

	@Schema(description = "开启导购（布尔归一）", example = "false")
	public Boolean is_open_salesman;

	@Schema(description = "展示导购", example = "1")
	public Integer show_salesperson;

	@Schema(description = "固定导购二维码 URL", nullable = true)
	public String fixed_salesperson_qrcode_url;

	// ── format 派生键 ──

	@Schema(description = "完整地址（直辖市省略市级拼接）", example = "北京市东城区示例路1号")
	public String store_address;

	@Schema(description = "店铺名称（同 name）", example = "示例店铺")
	public String store_name;

	@Schema(description = "电话（同 mobile）", example = "13800138000")
	public String phone;

	@Schema(description = "距离展示（缺省空串）", example = "")
	public String distance_show;

	@Schema(description = "距离单位（缺省空串）", example = "")
	public String distance_unit;

	@Schema(
			description =
					"商家自配送配置（Redis 或默认模板 {is_open:false,min_amount:0,freight_fee:0,"
							+ "rule:[{selected:false,full:0,freight_fee:0}×2]}）",
			example = "{\"is_open\":false,\"min_amount\":0,\"freight_fee\":0,"
					+ "\"rule\":[{\"selected\":false,\"full\":0,\"freight_fee\":0},"
					+ "{\"selected\":false,\"full\":0,\"freight_fee\":0}]}")
	public Object selfDeliveryRule;

	// ── subApproveInfo 追加键 ──

	@Schema(
			description =
					"同城业务类型字典（固定 map：1 食品小吃/2 饮料/3 鲜花绿植/8 文印票务/9 便利店/13 水果生鲜/"
							+ "19 同城电商/20 医药/21 蛋糕/24 酒品/25 小商品市场/26 服装/27 汽修零配/28 数码家电/"
							+ "29 小龙虾/50 个人/51 火锅 等）",
			example = "{\"1\":\"食品小吃\",\"2\":\"饮料\",\"9\":\"便利店\"}")
	public Object business_list;

	@Schema(
			description =
					"腾讯静态地图 URL（lat/lng 缺省 39.908739,116.397513；key 取 common.qqmap-key 配置）",
			example = "http://apis.map.qq.com/ws/staticmap/v2/?key=&size=500x249&zoom=16"
					+ "&center=39.908739,116.397513&markers=color:blue|label:A|39.908739,116.397513")
	public String qqmapimg;

	@Schema(description = "关联经销商摘要（merchant_id=0 且 dealer_id≠0 才非 null；未关联显式 null）", nullable = true)
	public BsPaySubApproveOperatorSummaryDoc dealer_info;
	@Schema(description = "公司是否开通达达配送（bspay_company_rel_dada.is_open；无记录 false）", example = "false")
	public Boolean company_dada_open;

	@Schema(
			description = "关联商户摘要（条件键：店铺 merchant_id≠0 才出现；4 键，见 BsPaySubApproveOperatorSummary）",
			nullable = true)
	public BsPaySubApproveOperatorSummaryDoc merchant_info;
}
