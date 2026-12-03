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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取基础设置成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * MerchantSettingController.getBase:114-121）。data 恒 5 键：status/display_on_pc/settled_type/content/h5url。
 * 证据：{@code MerchantBaseSettingQueryService.getBaseSetting:37-49} →
 * {@code MerchantBaseSettingSaveService.loadCompanyBaseSetting:48-108}（Redis settlementAgreement:{companyId}，
 * 缺省 status=false/display_on_pc="false"/settled_type=[]/content=""，解码失败回退缺省；
 * status 归一 Boolean（String.valueOf(trim)=="false" → false 否则 true）、display_on_pc 归一字符串 "true"/"false"、
 * settled_type 归一字符串数组、content 归一字符串）+ h5url = "https://" + (companys.h5_domain 非空白 ? h5_domain :
 * "m"+companyId+H5 域名后缀) + "/subpages/merchant/login"（CompanysCompanyDomainInfoRead.getDomainInfo）。
 * 副作用：无（只读 Redis + 可能的 companys SELECT）。
 * @Activated(routeAlias="merchant.basesetting.get")。
 */
@Schema(name = "MerchantBaseSettingGetSuccessEnvelope")
public class MerchantBaseSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "基础设置（恒 5 键）")
	public MerchantBaseSettingGetDataDoc data;

	@Schema(name = "MerchantBaseSettingGetData")
	public static class MerchantBaseSettingGetDataDoc {

		@Schema(description = "是否允许加盟商入驻（布尔；Redis 缺省/解码失败 false；存储值字符串化 trim 后 ==\"false\" → false，其余 true）", example = "true")
		public Boolean status;

		@Schema(description = "是否在 PC 端展示入口（**字符串** \"true\"/\"false\"，非布尔；缺省 \"false\"）", example = "true")
		public String display_on_pc;

		@Schema(description = "允许加盟商入驻类型（字符串数组；取值 enterprise 企业 / soletrader 个体工商户；缺省 []）", example = "[\"enterprise\",\"soletrader\"]")
		public List<String> settled_type;

		@Schema(description = "入驻协议内容（字符串，可为富文本；缺省 \"\"）", example = "欢迎入驻本协议…")
		public String content;

		@Schema(
				description = "商户 H5 登录页地址（https://{h5_domain 或 m+companyId+H5 域名后缀}/subpages/merchant/login）",
				example = "https://m1.example.com/subpages/merchant/login")
		public String h5url;
	}
}