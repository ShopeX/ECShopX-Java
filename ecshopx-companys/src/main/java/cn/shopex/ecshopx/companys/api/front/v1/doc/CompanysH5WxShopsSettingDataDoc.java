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
 * 仅 OpenAPI 文档；门店通用配置 data（语言切片条件键 logo/intro/brand_name/background；**自营店行存在且切片非空 → brand_name/logo 被自营店 name/logo 覆盖（?? 空串）**）。
 */
@Schema(name = "CompanysH5WxShopsSettingData")
public class CompanysH5WxShopsSettingDataDoc {

	@Schema(description = "门店 logo（条件键；自营店覆盖）", nullable = true)
	public Object logo;

	@Schema(description = "门店简介（条件键）", nullable = true)
	public Object intro;

	@Schema(description = "品牌名（条件键；自营店覆盖）", nullable = true)
	public Object brand_name;

	@Schema(description = "背景（条件键）", nullable = true)
	public Object background;
}
