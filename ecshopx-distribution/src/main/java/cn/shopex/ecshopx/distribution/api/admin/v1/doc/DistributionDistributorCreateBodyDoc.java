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
import java.util.List;

/**
 * 仅 OpenAPI 文档；创建店铺请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DistributorController.createDistributor} + {@code DistributorCreateParamValidator.validate}
 * + {@code DistributorCreateService.performInsertAndEvents} + {@code DistributorCreateOrchestrator.create}。
 * 必填：name/contact/mobile/hour/is_ziti/distribution_type；条件必填：lng/lat/regions_id/regions（非 distributor_self）、
 * shop_code（非 is_dada）、merchant_id（distribution_type=1）、offline_aftersales_address（offline_aftersales_self/other）。
 * 校验失败 → ResourceException → 嵌入 422；body 空 → BadRequest 缺少必填字段: offline_aftersales_other（嵌入 422）；
 * distributorIds 非空 → Forbidden 无权限通过该方式创建店铺（嵌入 403）。
 */
@Schema(name = "DistributionDistributorCreateBody", description = "创建店铺请求体（CT 依赖合并；多数字段可选，核心字段必填）")
public class DistributionDistributorCreateBodyDoc {

	@Schema(description = "店铺名称（**必填**；≤255；重复 → 422 店铺名称已存在）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "旗舰店")
	public String name;

	@Schema(description = "联系人（**必填**；≤255）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
	public String contact;

	@Schema(description = "手机号（**必填**；手机/固话格式；重复 → 422 店铺手机号已存在）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "13800000000")
	public String mobile;

	@Schema(description = "营业时间（**必填**；≤150）", requiredMode = Schema.RequiredMode.REQUIRED, example = "09:00-21:00")
	public String hour;

	@Schema(description = "是否支持自提（**必填**；truthy）", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
	public Object is_ziti;

	@Schema(description = "店铺类型（**必填**；=1 时 merchant_id 必填）", requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object distribution_type;

	@Schema(description = "商户 id（distribution_type=1 必填；否则来自 JWT）", example = "1")
	public Object merchant_id;

	@Schema(description = "是否总部自提（truthyOne；为 false 时 lng/lat/regions_id/regions 必填）", example = "0")
	public Object distributor_self;

	@Schema(description = "经度（非 distributor_self 必填）", example = "121.47")
	public String lng;

	@Schema(description = "纬度（非 distributor_self 必填）", example = "31.23")
	public String lat;

	@Schema(description = "区域编码（非 distributor_self 必填；数组/JSON）")
	public Object regions_id;

	@Schema(description = "区域名称（非 distributor_self 必填；数组/JSON）")
	public Object regions;

	@Schema(description = "详细地址（≤255）")
	public String address;

	@Schema(description = "门牌号")
	public String house_number;

	@Schema(description = "省")
	public String province;

	@Schema(description = "市")
	public String city;

	@Schema(description = "区")
	public String area;

	@Schema(description = "是否达达（truthy；为 false 时 shop_code 必填）", example = "false")
	public Object is_dada;

	@Schema(description = "店铺编号（非 is_dada 必填；[A-Za-z0-9-]+；重复 → 422 店铺编号已存在）", example = "SH001")
	public String shop_code;

	@Schema(description = "固定电话（可选；固话格式或 \"0\"）", example = "021-12345678")
	public String contract_phone;

	@Schema(description = "店铺介绍（≤1000）")
	public String introduce;

	@Schema(description = "logo")
	public String logo;

	@Schema(description = "banner")
	public String banner;

	@Schema(description = "是否配送（truthy；ziti/delivery/self_delivery 至少一种）", example = "true")
	public Object is_delivery;

	@Schema(description = "是否自配送（truthy）", example = "false")
	public Object is_self_delivery;

	@Schema(description = "是否平台门店购买（truthy）")
	public Object is_platform_store_buy;

	@Schema(description = "自动同步商品（truthy）")
	public Object auto_sync_goods;

	@Schema(description = "是否审核商品（truthy）")
	public Object is_audit_goods;

	@Schema(description = "是否营业（\"true\"/\"1\" → true）")
	public Object is_open;

	@Schema(description = "费率（整数，缺省 0）")
	public Object rate;

	@Schema(description = "业务类型（整数）")
	public Object business;

	@Schema(description = "区域权限 id")
	public Object regionauth_id;

	@Schema(description = "店铺分类 id")
	public Object distributor_category_id;

	@Schema(description = "是否需要街道（truthy）")
	public Object is_require_subdistrict;

	@Schema(description = "是否需要楼栋（truthy）")
	public Object is_require_building;

	@Schema(description = "线下售后（truthy → 0/1）")
	public Object offline_aftersales;

	@Schema(description = "线下售后自提（Boolean；true 时 offline_aftersales_address 必填）")
	public Object offline_aftersales_self;

	@Schema(description = "线下售后其他（Boolean；true 时 offline_aftersales_address 必填）")
	public Object offline_aftersales_other;

	@Schema(description = "线下售后分销员 id")
	public Object offline_aftersales_distributor_id;

	@Schema(description = "退货地址（offline_aftersales_self/other 为 true 时必填；对象 name/regions/regions_id/address/mobile/hours 必填，area_code 可选）")
	public OfflineAftersalesAddressDoc offline_aftersales_address;

	@Schema(description = "运费时间（整数，缺省 2）")
	public Object freight_time;

	@Schema(description = "是否退运费（整数，缺省 0）")
	public Object is_refund_freight;

	@Schema(description = "达达门店创建（Boolean）")
	public Object dada_shop_create;

	@Schema(description = "闪送门店创建（Boolean）")
	public Object shansong_shop_create;

	@Schema(description = "闪送门店 id")
	public Object shansong_store_id;

	@Schema(description = "旺店通门店编号（重复 → 422 旺店通门店已绑定其他店铺）")
	public String wdt_shop_no;

	@Schema(description = "旺店通门店 id")
	public Object wdt_shop_id;

	@Schema(description = "聚水潭店铺 id（>0 重复 → 422 聚水潭店铺已绑定其他店铺）")
	public Object jst_shop_id;

	@Schema(description = "支付主体（整数，缺省 0）")
	public Object payment_subject;

	@Schema(description = "来源（整数，缺省 1）")
	public Object source_from;

	@Schema(description = "企业微信部门 id（整数，缺省 0）")
	public Object wechat_work_department_id;

	@Schema(description = "是否分销员（缺省 true）")
	public Object is_distributor;

	@Schema(description = "自提点 id（标量/数组）")
	public Object pickup_location;

	@Schema(description = "店铺 id 列表（**必须为空/null**，非空 → 403 无权限通过该方式创建店铺）")
	public List<Object> distributorIds;

	@Schema(name = "DistributionDistributorCreateOfflineAddress", description = "退货地址对象")
	public static class OfflineAftersalesAddressDoc {

		@Schema(description = "退货点名称（**必填**）", requiredMode = Schema.RequiredMode.REQUIRED)
		public String name;

		@Schema(description = "退货点区域名称（**必填**）", requiredMode = Schema.RequiredMode.REQUIRED)
		public Object regions;

		@Schema(description = "退货点区域编码（**必填**）", requiredMode = Schema.RequiredMode.REQUIRED)
		public Object regions_id;

		@Schema(description = "退货点地址（**必填**）", requiredMode = Schema.RequiredMode.REQUIRED)
		public String address;

		@Schema(description = "退货点电话（**必填**）", requiredMode = Schema.RequiredMode.REQUIRED)
		public String mobile;

		@Schema(description = "退货点营业时间（**必填**）", requiredMode = Schema.RequiredMode.REQUIRED)
		public String hours;

		@Schema(description = "区号（可选；拼接 mobile 前缀）")
		public String area_code;
	}
}