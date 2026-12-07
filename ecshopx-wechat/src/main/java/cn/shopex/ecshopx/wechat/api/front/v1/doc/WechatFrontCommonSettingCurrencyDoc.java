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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；首页配置中的默认货币块（CompanyDefaultCurrencyService.toCurResponseMap）。
 *
 * <p>取公司 is_default=true 的汇率行；**查无时会插入一条 CNY 默认行**（￥、rate 1、use_platform normal）后再返回。
 * **值为 null 的字段被省略**，故键数可变（最多 8 键）；rate 为整数时输出整数而非 1.0。
 */
@Schema(name = "WechatFrontCommonSettingCurrency", description = "默认货币（最多 8 键，null 字段省略）")
public class WechatFrontCommonSettingCurrencyDoc {

	@Schema(description = "汇率行 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "货币缩写（默认 CNY）", example = "CNY")
	public String currency;

	@Schema(description = "货币描述（默认「中国人民币」）", example = "中国人民币")
	public String title;

	@Schema(description = "货币符号（默认 ￥）", example = "￥")
	public String symbol;

	@Schema(description = "与人民币汇率（**整数值输出整数**，默认 1）", example = "1")
	public Number rate;

	@Schema(description = "是否默认货币（本块恒 true）", example = "true")
	public Boolean is_default;

	@Schema(description = "适用端（service/normal，默认 normal）", example = "normal")
	public String use_platform;
}
