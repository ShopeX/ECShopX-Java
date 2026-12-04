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
 * 仅 OpenAPI 文档；站点基本信息 data（wxShopsSetting 语言切片条件键〔写侧 logo/intro/brand_name/background〕+ protocol 恒写入 {member_register,privacy} 标题字符串〔Redis hash 或 DB 回填；无 → 空串〕）。
 */
@Schema(name = "CompanysWxShopsBaseInfoData")
public class CompanysWxShopsBaseInfoDataDoc {

	@Schema(description = "门店 logo（**条件键：语言切片非空**）", nullable = true)
	public Object logo;

	@Schema(description = "门店简介（条件键）", nullable = true)
	public Object intro;

	@Schema(description = "品牌名（条件键）", nullable = true)
	public Object brand_name;

	@Schema(description = "背景（条件键）", nullable = true)
	public Object background;

	@Schema(description = "协议标题（恒写入；member_register/privacy → 标题字符串，无 → 空串）", example = "{\"member_register\":\"会员注册协议\",\"privacy\":\"隐私政策\"}")
	public java.util.Map<String, String> protocol;
}
