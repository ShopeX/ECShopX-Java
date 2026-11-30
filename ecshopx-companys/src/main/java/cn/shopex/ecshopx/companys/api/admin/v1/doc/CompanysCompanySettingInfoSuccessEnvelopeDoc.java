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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取商品配置信息成功信封，对应
 * {@code ApiResult.ok(CompanySettingReadService.getCompanySetting(companyId, lang))}：
 * Redis wxShopsSetting:{sha1(id)} 语言切片（键运行时决定，写入方归一化 5 键）+
 * 自营店存在时覆盖 brand_name/logo + 恒有 is_open_erp。
 */
@Schema(name = "CompanysCompanySettingInfoSuccessEnvelope")
public class CompanysCompanySettingInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "商品配置（微信小店展示配置语言切片 + is_open_erp；切片缺失时仅 {is_open_erp:false}）")
	public CompanysCompanySettingInfoDataDoc data;

	/**
	 * 字段证据：写入方 {@code CompanysAdminRequestMerge.buildWxShopsSettingNormalizedMerged}（country_code/logo/
	 * intro/brand_name/background 5 键归一化）→ {@code WxShopsSettingLangSliceHelper.innerMapForLang} 语言切片透传；
	 * {@code CompanySettingReadService.getCompanySetting}（自营店覆盖 brand_name/logo、is_open_erp 恒 put）。
	 */
	@Schema(name = "CompanysCompanySettingInfoData")
	public static class CompanysCompanySettingInfoDataDoc {

		@Schema(
				description = "语言标签（写入方归一化键；切片透传，未设置时缺省；**自营店覆盖不回填本键**）",
				nullable = true,
				example = "zh-CN")
		public String country_code;

		@Schema(
				description = "品牌名（切片值；**存在自营店（distribution_distributor.distributor_self=1）时覆盖为自营店 name**，null 归空串）",
				nullable = true,
				example = "示例品牌")
		public String brand_name;

		@Schema(
				description = "品牌 logo（切片值；存在自营店时覆盖为自营店 logo，null 归空串）",
				nullable = true,
				example = "https://cdn.example.com/images/brand-logo.png")
		public String logo;

		@Schema(description = "品牌简介（切片值；未设置时缺省）", nullable = true, example = "专注好物")
		public String intro;

		@Schema(description = "背景图（切片值；写入方缺省空串）", nullable = true, example = "https://cdn.example.com/images/brand-bg.png")
		public String background;

		@Schema(
				description = "是否开启 ShopEx ERP（**恒有**：共享 Redis ShopexerpSetting:{sha1(id)} 的 is_open，"
						+ "Boolean true / 非 0 数值为 true；缺失/解析失败 false）",
				example = "false")
		public Boolean is_open_erp;
	}
}