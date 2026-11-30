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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建店铺成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * DistributorController:313）。data 为新建店铺行（{@code DistributorRowMaps.toApiRow}:32-109，恒 73 键）。
 * regions_id/regions 为 JSON 解码列表（或原始字符串）；merchant_name null 归 ""；regionauth_id/distributor_category_id null 归 0。
 */
@Schema(name = "DistributionDistributorCreateSuccessEnvelope")
public class DistributionDistributorCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建店铺行（恒 73 键）")
	public DistributorRowDoc data;

	@Schema(name = "DistributionDistributorCreateRow", description = "店铺行（恒 73 键）")
	public static class DistributorRowDoc {

		@Schema(description = "店铺（分销员）id", example = "1")
		public Long distributor_id;

		@Schema(description = "门店 id（缺省 0）", example = "0")
		public Long shop_id;

		@Schema(description = "是否分销员")
		public Boolean is_distributor;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "手机号")
		public String mobile;

		@Schema(description = "详细地址")
		public String address;

		@Schema(description = "门牌号")
		public String house_number;

		@Schema(description = "店铺名称")
		public String name;

		@Schema(description = "名称首字母")
		public String first_letter;

		@Schema(description = "自动同步商品")
		public Boolean auto_sync_goods;

		@Schema(description = "logo")
		public String logo;

		@Schema(description = "固定电话（缺省 \"0\"）")
		public String contract_phone;

		@Schema(description = "banner")
		public String banner;

		@Schema(description = "联系人")
		public String contact;

		@Schema(description = "是否有效（字符串 true/false）")
		public String is_valid;

		@Schema(description = "经度")
		public String lng;

		@Schema(description = "纬度")
		public String lat;

		@Schema(description = "子店铺数（缺省 0）")
		public Integer child_count;

		@Schema(description = "是否默认（缺省 0）")
		public Integer is_default;

		@Schema(description = "是否审核商品")
		public Boolean is_audit_goods;

		@Schema(description = "是否支持自提")
		public Boolean is_ziti;

		@Schema(description = "是否平台门店购买")
		public Boolean is_platform_store_buy;

		@Schema(description = "区域编码（JSON 解码列表或原始字符串）")
		public Object regions_id;

		@Schema(description = "区域名称（JSON 解码列表或原始字符串）")
		public Object regions;

		@Schema(description = "是否国内（缺省 1）")
		public Integer is_domestic;

		@Schema(description = "是否直营（缺省 1）")
		public Integer is_direct_store;

		@Schema(description = "省")
		public String province;

		@Schema(description = "是否配送")
		public Boolean is_delivery;

		@Schema(description = "市")
		public String city;

		@Schema(description = "区")
		public String area;

		@Schema(description = "营业时间")
		public String hour;

		@Schema(description = "创建时间（Unix 秒）")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）")
		public Long updated;

		@Schema(description = "店铺编号")
		public String shop_code;

		@Schema(description = "企业微信部门 id（缺省 0）")
		public Integer wechat_work_department_id;

		@Schema(description = "是否总部自提（0/1）")
		public Integer distributor_self;

		@Schema(description = "区域权限 id（null/0 归 0）")
		public Long regionauth_id;

		@Schema(description = "是否营业（字符串 true/false）")
		public String is_open;

		@Schema(description = "费率")
		public Integer rate;

		@Schema(description = "是否达达")
		public Boolean is_dada;

		@Schema(description = "业务类型")
		public Integer business;

		@Schema(description = "达达门店创建")
		public Boolean dada_shop_create;

		@Schema(description = "闪送门店创建")
		public Boolean shansong_shop_create;

		@Schema(description = "闪送门店 id")
		public Long shansong_store_id;

		@Schema(description = "店铺介绍")
		public String introduce;

		@Schema(description = "商户 id（缺省 0）")
		public Long merchant_id;

		@Schema(description = "商户名（null 归 \"\"）")
		public String merchant_name;

		@Schema(description = "店铺类型（缺省 0）")
		public Integer distribution_type;

		@Schema(description = "是否需要街道")
		public Boolean is_require_subdistrict;

		@Schema(description = "是否需要楼栋")
		public Boolean is_require_building;

		@Schema(description = "配送距离（缺省 0）")
		public Integer delivery_distance;

		@Schema(description = "线下售后（0/1）")
		public Integer offline_aftersales;

		@Schema(description = "线下售后自提（0/1）")
		public Integer offline_aftersales_self;

		@Schema(description = "线下售后分销员 id")
		public String offline_aftersales_distributor_id;

		@Schema(description = "线下售后其他（0/1）")
		public Integer offline_aftersales_other;

		@Schema(description = "是否自配送")
		public Boolean is_self_delivery;

		@Schema(description = "运费时间（缺省 2）")
		public Integer freight_time;

		@Schema(description = "是否退运费（缺省 0）")
		public Integer is_refund_freight;

		@Schema(description = "旺店通门店编号")
		public String wdt_shop_no;

		@Schema(description = "旺店通门店 id（缺省 0）")
		public Long wdt_shop_id;

		@Schema(description = "聚水潭店铺 id（缺省 0）")
		public Long jst_shop_id;

		@Schema(description = "快诊门店 id（缺省 0）")
		public Long kuaizhen_store_id;

		@Schema(description = "开放分账（缺省 0）")
		public Long open_divided;

		@Schema(description = "支付主体（缺省 0）")
		public Integer payment_subject;

		@Schema(description = "店铺分类 id（null 归 0）")
		public Long distributor_category_id;

		@Schema(description = "审核状态")
		public Boolean review_status;

		@Schema(description = "经销商 id（缺省 0）")
		public Integer dealer_id;

		@Schema(description = "分账信息")
		public String split_ledger_info;

		@Schema(description = "bspay 分账信息")
		public String bspay_split_ledger_info;

		@Schema(description = "来源（缺省 1）")
		public Integer source_from;

		@Schema(description = "是否开启业务员")
		public Boolean is_open_salesman;

		@Schema(description = "展示业务员（缺省 1）")
		public Integer show_salesperson;

		@Schema(description = "固定业务员二维码 url")
		public String fixed_salesperson_qrcode_url;
	}
}