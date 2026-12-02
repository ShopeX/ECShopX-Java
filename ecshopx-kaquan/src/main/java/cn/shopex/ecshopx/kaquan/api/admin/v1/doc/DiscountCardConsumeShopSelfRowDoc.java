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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；兑换券核销软失败可选店铺列表的**平台自营总店占位行**（仅 is_all 分支置于 list 首位）。
 * 证据：{@code DistributorSelfMetaService.getDistributorSelfSimpleInfo}——先写 11 个显式键
 * （distributor_id=0、company_id、name/logo/shop_code/hour/mobile/contract_phone/contact/store_name/store_address，
 * 存在 distributor_self=1 的真实总店时以 formatStoreInfoOnly 覆盖展示字段），
 * 再 putIfAbsent 补 {@code DistributorRowMaps.toApiRow}(空 Distributor) 的其余键（空实体默认值，多为 null），
 * 移除 source_from/merchant_name，regions_id/regions/is_dada/dada_shop_create/shansong_shop_create 置 null；
 * 调用方 {@code DiscountCardConsumeSoftFailDistributorListService} 追加 is_center=true。共 74 固定键。
 */
@Schema(
		name = "DiscountCardConsumeShopSelfRow",
		description = "平台自营总店占位行（distributor_id=0，is_center=true；仅 is_all 分支 list 首位；74 固定键）")
public class DiscountCardConsumeShopSelfRowDoc {

	@Schema(description = "固定 0（平台自营占位）", example = "0")
	public Long distributor_id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "展示名（缺省「平台自营」；存在真实总店时为其名称）", example = "平台自营")
	public String name;

	@Schema(description = "logo（缺省空串；真实总店覆盖）", example = "")
	public String logo;

	@Schema(description = "店铺编码（缺省空串；真实总店覆盖）", example = "")
	public String shop_code;

	@Schema(description = "营业时间（缺省空串；真实总店覆盖）", example = "")
	public String hour;

	@Schema(description = "手机号（缺省空串；真实总店覆盖）", example = "")
	public String mobile;

	@Schema(description = "合同电话（缺省空串；真实总店覆盖）", example = "")
	public String contract_phone;

	@Schema(description = "联系人（缺省空串；真实总店覆盖）", example = "")
	public String contact;

	@Schema(description = "门店名（缺省「平台自营」；真实总店覆盖）", example = "平台自营")
	public String store_name;

	@Schema(description = "门店地址（缺省空串；真实总店覆盖）", example = "")
	public String store_address;

	@Schema(description = "固定 true（总店标记，调用方追加）", example = "true")
	public Boolean is_center;

	@Schema(description = "父店铺 ID（空实体默认 0）", example = "0")
	public Long shop_id;

	@Schema(description = "是否分销商（空实体默认 true）", example = "true")
	public Boolean is_distributor;

	@Schema(description = "地址（空实体默认 null）")
	public String address;

	@Schema(description = "门牌号（空实体默认 null）")
	public String house_number;

	@Schema(description = "名称首字母（空实体默认空串）", example = "")
	public String first_letter;

	@Schema(description = "自动同步商品（空实体默认 false）", example = "false")
	public Boolean auto_sync_goods;

	@Schema(description = "banner（空实体默认 null）")
	public String banner;

	@Schema(description = "是否有效（空实体默认 \"true\"）", example = "true")
	public String is_valid;

	@Schema(description = "经度（空实体默认 null）")
	public String lng;

	@Schema(description = "纬度（空实体默认 null）")
	public String lat;

	@Schema(description = "子店铺数（空实体默认 0）", example = "0")
	public Integer child_count;

	@Schema(description = "是否默认（空实体默认 0；注意普通店铺行为 Boolean）", example = "0")
	public Integer is_default;

	@Schema(description = "是否审核商品（空实体默认 false）", example = "false")
	public Boolean is_audit_goods;

	@Schema(description = "是否自提（空实体默认 false）", example = "false")
	public Boolean is_ziti;

	@Schema(description = "是否平台门店购买（空实体默认 false）", example = "false")
	public Boolean is_platform_store_buy;

	@Schema(description = "区域 ID（占位行恒 null）")
	public Object regions_id;

	@Schema(description = "区域（占位行恒 null）")
	public Object regions;

	@Schema(description = "是否国内（空实体默认 1）", example = "1")
	public Integer is_domestic;

	@Schema(description = "是否直营店（空实体默认 1）", example = "1")
	public Integer is_direct_store;

	@Schema(description = "省（空实体默认 null）")
	public String province;

	@Schema(description = "是否配送（空实体默认 true）", example = "true")
	public Boolean is_delivery;

	@Schema(description = "市（空实体默认 null）")
	public String city;

	@Schema(description = "区（空实体默认 null）")
	public String area;

	@Schema(description = "创建时间（空实体默认 null）")
	public Long created;

	@Schema(description = "更新时间（空实体默认 null）")
	public Long updated;

	@Schema(description = "企微部门 ID（空实体默认 0）", example = "0")
	public Integer wechat_work_department_id;

	@Schema(description = "是否总店（空实体默认 0）", example = "0")
	public Integer distributor_self;

	@Schema(description = "区域权限 ID（空实体默认 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "是否营业（空实体默认 \"false\"）", example = "false")
	public String is_open;

	@Schema(description = "费率（空实体默认 null）")
	public Integer rate;

	@Schema(description = "是否达达（占位行恒 null）")
	public Object is_dada;

	@Schema(description = "经营范围（空实体默认 null）")
	public Integer business;

	@Schema(description = "达达门店创建（占位行恒 null）")
	public Object dada_shop_create;

	@Schema(description = "闪送门店创建（占位行恒 null）")
	public Object shansong_shop_create;

	@Schema(description = "闪送门店 ID（空实体默认 null）")
	public Long shansong_store_id;

	@Schema(description = "介绍（空实体默认 null）")
	public String introduce;

	@Schema(description = "商户 ID（空实体默认 0）", example = "0")
	public Long merchant_id;

	@Schema(description = "分销类型（空实体默认 0）", example = "0")
	public Integer distribution_type;

	@Schema(description = "是否要求街道（空实体默认 false）", example = "false")
	public Boolean is_require_subdistrict;

	@Schema(description = "是否要求楼栋（空实体默认 false）", example = "false")
	public Boolean is_require_building;

	@Schema(description = "配送距离（空实体默认 0）", example = "0")
	public Integer delivery_distance;

	@Schema(description = "线下售后（空实体默认 0）", example = "0")
	public Integer offline_aftersales;

	@Schema(description = "线下售后-自营（空实体默认 0）", example = "0")
	public Integer offline_aftersales_self;

	@Schema(description = "线下售后-店铺 ID（空实体默认 null）")
	public String offline_aftersales_distributor_id;

	@Schema(description = "线下售后-其他（空实体默认 0）", example = "0")
	public Integer offline_aftersales_other;

	@Schema(description = "是否商家自配送（空实体默认 false）", example = "false")
	public Boolean is_self_delivery;

	@Schema(description = "运费时效（空实体默认 2）", example = "2")
	public Integer freight_time;

	@Schema(description = "是否退运费（空实体默认 0；真实总店覆盖）", example = "0")
	public Integer is_refund_freight;

	@Schema(description = "旺店通店铺编号（空实体默认 null）")
	public String wdt_shop_no;

	@Schema(description = "旺店通店铺 ID（空实体默认 0）", example = "0")
	public Long wdt_shop_id;

	@Schema(description = "聚水潭店铺 ID（空实体默认 0）", example = "0")
	public Long jst_shop_id;

	@Schema(description = "快阵门店 ID（空实体默认 0）", example = "0")
	public Long kuaizhen_store_id;

	@Schema(description = "分账开关（空实体默认 0）", example = "0")
	public Long open_divided;

	@Schema(description = "支付主体（空实体默认 0）", example = "0")
	public Integer payment_subject;

	@Schema(description = "店铺分类 ID（空实体默认 0）", example = "0")
	public Long distributor_category_id;

	@Schema(description = "审核状态（空实体默认 false）", example = "false")
	public Boolean review_status;

	@Schema(description = "经销商 ID（空实体默认 0）", example = "0")
	public Integer dealer_id;

	@Schema(description = "分账信息（空实体默认 null）")
	public String split_ledger_info;

	@Schema(description = "BSPay 分账信息（空实体默认 null）")
	public String bspay_split_ledger_info;

	@Schema(description = "是否开启业务员（空实体默认 false）", example = "false")
	public Boolean is_open_salesman;

	@Schema(description = "展示业务员（空实体默认 1）", example = "1")
	public Integer show_salesperson;

	@Schema(description = "固定业务员二维码 URL（空实体默认 null）")
	public String fixed_salesperson_qrcode_url;
}