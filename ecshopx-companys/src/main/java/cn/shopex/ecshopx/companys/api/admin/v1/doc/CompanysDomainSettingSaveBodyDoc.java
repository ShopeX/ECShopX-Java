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
 * 仅 OpenAPI 文档；保存域名配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CompanysController.setDomainSetting}（CompanysAdminRequestMerge + applyQueryEmptyDomainParams：
 * query 显式空串补入）→ {@code CompanysDomainSettingService.setDomainSetting}（仅读 pc_domain/h5_domain，
 * stripToDomainHost 去 http(s):// 与路径；占用校验；空串=清空）。
 */
@Schema(
		name = "CompanysDomainSettingSaveBody",
		description =
				"保存域名配置请求体（仅 pc_domain/h5_domain 两键；均可选，键出现即处理：strip 后空串=清空该域名；"
						+ "两键均缺失时不写库、仅返回 company_id）")
public class CompanysDomainSettingSaveBodyDoc {

	@Schema(
			description = "PC 自定义域名（可选；String.valueOf 后去 http:// 与 https://、截断首个 / 后路径、trim；"
					+ "非空时查占用（saas_domain 缓存→pc_domain→h5_domain→默认域名 s{id}/m{id} 模式），"
					+ "被其他公司占用报「域名被占用：{domain}」HTTP 200+422；空串=清空；query 显式空串也会并入）",
			nullable = true,
			example = "shop.example.com")
	public String pc_domain;

	@Schema(
			description = "H5 自定义域名（可选；同 pc_domain 规则：strip、占用校验、空串清空、query 显式空串并入）",
			nullable = true,
			example = "m.example.com")
	public String h5_domain;
}