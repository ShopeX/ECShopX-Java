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
 * 仅 OpenAPI 文档；获取指定店铺信息相对基础门店行（{@code DistributionAdminListRow}）的**附加键**
 * （DistributorInfoQueryHandlerImpl.handle:88-136）。与基础行以 allOf 组合。
 * business_list 固定 23 经营类目映射；adapayMemberInfo 多分支联合；offline_aftersales_address 对象（22 键）或 []；
 * platform_setting 恒 9 键；dealer 条件出现；datapass_block=1 时 mobile/contact 及会员敏感字段脱敏。
 */
@Schema(name = "DistributionDistributorInfoExtra", description = "店铺详情附加键（allOf 组合基础门店行）")
public class DistributionDistributorInfoExtraDoc {

	@Schema(
			description =
					"经营类目映射 {code: 名称}（固定 23 项：1 食品小吃/2 饮料/3 鲜花绿植/8 文印票务/9 便利店/13 水果生鲜/19 同城电商/20 医药/21 蛋糕/24 酒品/"
							+ "25 小商品市场/26 服装/27 汽修零配/28 数码家电/29 小龙虾/50 个人/51 火锅/53 个护美妆/55 母婴/57 家居家纺/59 手机/61 家装/5 其他）",
			example = "{\"1\":\"食品小吃\",\"2\":\"饮料\",\"5\":\"其他\"}")
	public Object business_list;

	@Schema(description = "是否开通同城配送", example = "false")
	public Boolean is_local_delivery;

	@Schema(description = "是否开通 Adapay 账户（legacy：audit_state 缺失/null→true；数字 0→true；字符串 C→true）", example = "true")
	public Boolean is_openAccount;

	@Schema(description = "Adapay 会员信息段（多分支联合）")
	public DistributionDistributorInfoAdapayMemberDoc adapayMemberInfo;

	@Schema(description = "腾讯静态地图 URL（由 lat/lng 拼接）", example = "http://apis.map.qq.com/ws/staticmap/v2/?key=&size=500x249&zoom=16&center=39.908739,116.397513")
	public String qqmapimg;

	@Schema(description = "关联经销商（仅 dealer_id>0 且详情非空时出现）", nullable = true)
	public DistributionDistributorInfoDealerDoc dealer;

	@Schema(description = "是否关联经销商", example = "false")
	public Boolean is_rel_dealer;

	@Schema(description = "数据通行证拦截标记（1 拦截并脱敏；0 否）", example = "0")
	public Integer datapass_block;

	@Schema(description = "商户名（merchant_id>0 取商户名；否则 \"\"）", example = "")
	public String merchant_name;

	@Schema(
			description = "线下售后地址（对象 22 键，或无地址时 []）",
			oneOf = {
				DistributionDistributorInfoOfflineAddressDoc.class,
				DistributionDistributorInfoEmptyArrayDoc.class
			})
	public Object offline_aftersales_address;

	@Schema(description = "平台订单时效设置（恒 9 键）")
	public DistributionDistributorInfoPlatformSettingDoc platform_setting;

	@Schema(description = "是否退运费（platform_setting.is_refund_freight 缺失/0 时置 0）", nullable = true, example = "0")
	public Integer is_refund_freight;
}