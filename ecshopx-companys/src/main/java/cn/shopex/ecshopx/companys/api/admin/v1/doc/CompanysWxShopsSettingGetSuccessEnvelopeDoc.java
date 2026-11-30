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
 * 仅 OpenAPI 文档；获取门店通用配置成功信封，对应
 * {@code ApiResult.ok(WxShopsSettingGetService.getWxShopsSetting(companyId, countryCodeRaw))}。
 * 证据：{@code WxShopsSettingGetService}（:46-71）：
 * Redis wxShopsSetting:sha1(companyId)（{@code WxShopsSettingRedisReadService.load}:51-62，
 * 未命中/JSON 非法 → 空 Map）→ 语言切片 {@code WxShopsSettingLangSliceHelper.innerMapForLang}
 * （:31-58：loaded[lang] 为 Map → 拷贝；否则 intro/logo/brand_name 任一存在且非 Map → 整 Map 平铺回退；
 * 否则空）→ 切片非空时 putAll。
 * 写侧固定键（{@code WxShopsSettingSetService}:47-51）：logo/intro/brand_name/background（值透传）。
 * 自营店行存在（distributor_id 非 null）且 data 非空 → brand_name/logo 被自营店 name/logo 覆盖（??""）。
 * company_name 恒有（companys.company_name ?? ""）。
 * loaded 为空分支会调用 getOpenDistributorDivided（结果丢弃；其 Redis IO/解析失败 → 422
 * 「店铺隔离白名单设置读写失败」）。load 的 Redis 读取异常未捕获 → 500。
 */
@Schema(name = "CompanysWxShopsSettingGetSuccessEnvelope")
public class CompanysWxShopsSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "门店通用配置（company_name 恒有；其余 4 键仅语言切片命中时出现）")
	public CompanysWxShopsSettingGetDataDoc data;

	@Schema(
			name = "CompanysWxShopsSettingGetData",
			description = "company_name 恒有；logo/intro/brand_name/background 为写侧证实的切片键"
					+ "（仅切片命中时出现，遗留/外部写入可引入其余键，运行时决定）；"
					+ "自营店行存在且 data 非空时 brand_name/logo 被自营店值覆盖")
	public static class CompanysWxShopsSettingGetDataDoc {

		@Schema(description = "企业名称（**恒有**；companys.company_name，缺失归空串）", example = "示例企业")
		public String company_name;

		@Schema(
				description = "统一 logo（切片键；值透传，通常字符串 URL 或 null；"
						+ "自营店行存在且 data 非空时被自营店 logo 覆盖，缺失归空串）",
				example = "https://example.com/logo.png")
		public Object logo;

		@Schema(description = "门店简介（切片键；值透传，通常字符串或 null）", example = "欢迎光临示例门店")
		public Object intro;

		@Schema(
				description = "品牌名称（切片键；值透传，通常字符串或 null；"
						+ "自营店行存在且 data 非空时被自营店 name 覆盖，缺失归空串）",
				example = "示例品牌")
		public Object brand_name;

		@Schema(description = "背景图（切片键；值透传，通常字符串；写侧缺失归空串）", example = "")
		public Object background;
	}
}