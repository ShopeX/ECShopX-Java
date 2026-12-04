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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商城配置 data（wxShopsSetting 语言切片 putAll〔写侧固定键 logo/intro/brand_name/background，值透传；切片空则无这些键〕+ customer_switch 恒写入〔base setting，Number intValue 否则 0〕+ open_divided 恒写入）。
 * 语言配置缺失（langue.list 空且 loaded 非空）→ 422 不存在的多语言配置，请在多语言模块（langue）中补齐后再试。
 */
@Schema(name = "CompanysH5CompanySettingData")
public class CompanysH5CompanySettingDataDoc {

	@Schema(description = "门店 logo（**条件键：语言切片非空**；写侧透传值）", nullable = true)
	public Object logo;

	@Schema(description = "门店简介（条件键）", nullable = true)
	public Object intro;

	@Schema(description = "品牌名（条件键）", nullable = true)
	public Object brand_name;

	@Schema(description = "背景（条件键）", nullable = true)
	public Object background;

	@Schema(description = "客服开关（恒写入；base setting customer_switch intValue；非 Number → 0）", example = "0")
	public Integer customer_switch;

	@Schema(description = "店铺隔离白名单（恒写入；见 CompanysH5SettingOpenDivided）")
	public CompanysH5SettingOpenDividedDoc open_divided;
}
