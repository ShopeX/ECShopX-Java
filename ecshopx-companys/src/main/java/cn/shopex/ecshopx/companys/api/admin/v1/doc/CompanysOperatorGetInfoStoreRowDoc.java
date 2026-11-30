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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；is_app 富化的店铺行（{@code DistributorRowMaps.toApiRow} 基础列 +
 * {@code DistributorListRowFormatService} 格式化 + selfDeliveryRule + is_center）。
 * 平台自营行（is_center=true，{@code DistributorSelfMetaService}）为实体初始值 putIfAbsent 变体：
 * 无 phone/distance_show/distance_unit/selfDeliveryRule 键，移除 source_from/merchant_name，
 * regions_id/regions/is_dada/dada_shop_create/shansong_shop_create 强制 null，
 * name/store_name 缺省「平台自营」，存在真实自营店时仅覆盖非空格式化值。
 */
@Schema(name = "CompanysOperatorGetInfoStoreRow", description = "店铺明细行（普通店 / 平台自营变体）")
public class CompanysOperatorGetInfoStoreRowDoc {

	@Schema(description = "店铺 ID（平台自营行恒 0）", example = "129")
	public Long distributor_id;

	@Schema(description = "门店 ID")
	public Long shop_id;

	@Schema(description = "是否分销商（numericBool）", example = "true")
	public Boolean is_distributor;

	@Schema(description = "租户 ID", example = "100")
	public Long company_id;

	@Schema(description = "手机号")
	public String mobile;

	@Schema(description = "地址")
	public String address;

	@Schema(description = "门牌号")
	public String house_number;

	@Schema(description = "店铺名称（平台自营缺省「平台自营」）", example = "示例门店")
	public String name;

	@Schema(description = "名称首字母")
	public String first_letter;

	@Schema(description = "是否自动同步商品（numericBool）")
	public Boolean auto_sync_goods;

	@Schema(description = "logo（平台自营缺省空串）")
	public String logo;

	@Schema(description = "联系电话（平台自营缺省 \"0\"）")
	public String contract_phone;

	@Schema(description = "banner 图")
	public String banner;

	@Schema(description = "联系人（平台自营缺省空串）")
	public String contact;

	@Schema(description = "是否有效（字符串 \"true\"/\"false\"）", example = "true")
	public String is_valid;

	@Schema(description = "经度")
	public String lng;

	@Schema(description = "纬度")
	public String lat;

	@Schema(description = "子店数量")
	public Integer child_count;

	@Schema(description = "是否默认店（numericBool）")
	public Boolean is_default;

	@Schema(description = "是否审核商品（numericBool）")
	public Boolean is_audit_goods;

	@Schema(description = "是否支持自提（numericBool）")
	public Boolean is_ziti;

	@Schema(description = "是否平台仓可购（numericBool）")
	public Boolean is_platform_store_buy;

	@Schema(description = "区域 ID 列表（JSON/CSV 解码；解析失败保留原串；平台自营强制 null）")
	public Object regions_id;

	@Schema(description = "区域列表（同 regions_id；平台自营强制 null）")
	public Object regions;

	@Schema(description = "是否国内")
	public Integer is_domestic;

	@Schema(description = "是否直营店")
	public Integer is_direct_store;

	@Schema(description = "省")
	public String province;

	@Schema(description = "是否支持配送（numericBool）")
	public Boolean is_delivery;

	@Schema(description = "市")
	public String city;

	@Schema(description = "区")
	public String area;

	@Schema(description = "营业时间（平台自营缺省空串）")
	public String hour;

	@Schema(description = "创建时间（epoch）")
	public Long created;

	@Schema(description = "更新时间（epoch）")
	public Long updated;

	@Schema(description = "店铺编码（平台自营缺省空串）")
	public String shop_code;

	@Schema(description = "企业微信部门 ID")
	public Integer wechat_work_department_id;

	@Schema(description = "自营标记（0/1）")
	public Integer distributor_self;

	@Schema(description = "区域权限 ID（null/0 归 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "是否营业（字符串 \"true\"/\"false\"）")
	public String is_open;

	@Schema(description = "费率（非零整数 → rate/100 两位小数去尾零字符串；否则空串；平台自营为原始 null）")
	public String rate;

	@Schema(description = "是否达达（0/1；平台自营强制 null）")
	public Integer is_dada;

	@Schema(description = "业务类型")
	public Integer business;

	@Schema(description = "达达门店已创建（numericBool；平台自营强制 null）")
	public Boolean dada_shop_create;

	@Schema(description = "闪送门店已创建（原始布尔；平台自营强制 null）")
	public Boolean shansong_shop_create;

	@Schema(description = "闪送门店 ID")
	public Long shansong_store_id;

	@Schema(description = "简介")
	public String introduce;

	@Schema(description = "商户 ID")
	public Long merchant_id;

	@Schema(description = "商户名（null 归空串；平台自营行移除本键）")
	public String merchant_name;

	@Schema(description = "分销类型")
	public Integer distribution_type;

	@Schema(description = "是否需要子 district（numericBool）")
	public Boolean is_require_subdistrict;

	@Schema(description = "是否需要楼栋（numericBool）")
	public Boolean is_require_building;

	@Schema(description = "配送距离")
	public Integer delivery_distance;

	@Schema(description = "线下售后")
	public Integer offline_aftersales;

	@Schema(description = "线下售后自营")
	public Integer offline_aftersales_self;

	@Schema(description = "线下售后店铺 ID")
	public String offline_aftersales_distributor_id;

	@Schema(description = "线下售后其他")
	public Integer offline_aftersales_other;

	@Schema(description = "是否自配送（numericBool）")
	public Boolean is_self_delivery;

	@Schema(description = "配送时效")
	public Integer freight_time;

	@Schema(description = "是否退运费")
	public Integer is_refund_freight;

	@Schema(description = "旺店通店铺编号")
	public String wdt_shop_no;

	@Schema(description = "旺店通店铺 ID")
	public Long wdt_shop_id;

	@Schema(description = "聚水潭店铺 ID")
	public Long jst_shop_id;

	@Schema(description = "快阵门店 ID")
	public Long kuaizhen_store_id;

	@Schema(description = "开放分账")
	public Long open_divided;

	@Schema(description = "支付主体")
	public Integer payment_subject;

	@Schema(description = "店铺分类 ID（null 归 0）", example = "0")
	public Long distributor_category_id;

	@Schema(description = "审核状态（numericBool）")
	public Boolean review_status;

	@Schema(description = "经销商 ID")
	public Integer dealer_id;

	@Schema(description = "分账信息（原始 JSON 字符串）")
	public String split_ledger_info;

	@Schema(description = "BSPay 分账信息（原始 JSON 字符串）")
	public String bspay_split_ledger_info;

	@Schema(description = "来源（平台自营行移除本键）")
	public Integer source_from;

	@Schema(description = "是否开启导购（numericBool）")
	public Boolean is_open_salesman;

	@Schema(description = "展示导购")
	public Integer show_salesperson;

	@Schema(description = "固定导购二维码 URL")
	public String fixed_salesperson_qrcode_url;

	@Schema(description = "门店地址（省+市+区+地址；直辖市省略市；平台自营缺省空串）")
	public String store_address;

	@Schema(description = "门店名（=name；平台自营缺省「平台自营」）")
	public String store_name;

	@Schema(description = "电话（=mobile；平台自营行无本键）")
	public String phone;

	@Schema(description = "距离展示（缺省空串；平台自营行无本键）", example = "")
	public String distance_show;

	@Schema(description = "距离单位（缺省空串；平台自营行无本键）", example = "")
	public String distance_unit;

	@Schema(description = "自配送规则（Redis 配置或默认模板；平台自营行无本键；见 CompanysOperatorGetInfoSelfDeliveryRule）")
	public CompanysOperatorGetInfoSelfDeliveryRuleDoc selfDeliveryRule;

	@Schema(description = "是否平台自营（普通店 false；自营行 true）", example = "false")
	public Boolean is_center;

	@Schema(name = "CompanysOperatorGetInfoSelfDeliveryRule")
	public static class CompanysOperatorGetInfoSelfDeliveryRuleDoc {

		@Schema(description = "是否开启自配送（默认 false）", example = "false")
		public Boolean is_open;

		@Schema(description = "起送金额（默认 0）", example = "0")
		public Integer min_amount;

		@Schema(description = "运费（默认 0）", example = "0")
		public Integer freight_fee;

		@Schema(description = "阶梯规则（默认 2 条 {selected:false, full:0, freight_fee:0}）")
		@ArraySchema(schema = @Schema(implementation = CompanysOperatorGetInfoSelfDeliveryTierDoc.class))
		public List<Object> rule;
	}

	@Schema(name = "CompanysOperatorGetInfoSelfDeliveryTier")
	public static class CompanysOperatorGetInfoSelfDeliveryTierDoc {

		@Schema(description = "是否选中（默认 false）", example = "false")
		public Boolean selected;

		@Schema(description = "满额（默认 0）", example = "0")
		public Integer full;

		@Schema(description = "运费（默认 0）", example = "0")
		public Integer freight_fee;
	}
}