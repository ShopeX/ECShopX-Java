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
 * 仅 OpenAPI 文档；隐私更新请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CompanysController.setPrivacySetting}（query 首个非空白值 + body 覆盖；
 * 2 键白名单 pc_privacy_content/h5_privacy_content（null 跳过）+ country_code 语言选择）→
 * {@code CompanysPrivacySettingService.setPrivacySetting}（先读现值再 patch，String.valueOf 后整体写 Redis）。
 */
@Schema(
		name = "CompanysPrivacySettingSaveBody",
		description =
				"隐私更新请求体（2 内容键 + country_code；键出现且非 null 才覆盖，未传键保留现值；"
						+ "全部缺失时等价原值回写）")
public class CompanysPrivacySettingSaveBodyDoc {

	@Schema(
			description = "PC 端隐私协议内容（可选；非 null 才覆盖：String.valueOf（空串也写入清空）；未传保留现值）",
			example = "<p>PC 隐私协议（修订版）</p>")
	public Object pc_privacy_content;

	@Schema(description = "H5 端隐私协议内容（可选；同 pc 规则）", example = "<p>H5 隐私协议（修订版）</p>")
	public Object h5_privacy_content;

	@Schema(
			description = "语言标签（可选；merged 中取值（body 覆盖 query），toString+trim 非空原样作 Redis key 后缀，"
					+ "**不校验支持语种**；缺失/空白回落 zh-CN）",
			example = "zh-CN")
	public String country_code;
}