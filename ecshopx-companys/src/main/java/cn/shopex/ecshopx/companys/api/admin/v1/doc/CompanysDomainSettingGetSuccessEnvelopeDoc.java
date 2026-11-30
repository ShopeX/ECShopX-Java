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
 * 仅 OpenAPI 文档；获取域名配置成功信封，对应
 * {@code ApiResult.ok(CompanysDomainSettingService.getDomainSetting(companyId) + company_id 覆盖)}：
 * Redis domainSetting:{sha1(companyId)} 命中 → 缓存键透传（保存接口写入的 pc_domain/h5_domain）+ 2 默认域名键；
 * 未命中 → companys 行 18 键（toCompanyDataMap）+ 2 默认域名键 = 20 键；查无企业 → 仅 company_id + 2 默认域名键。
 */
@Schema(name = "CompanysDomainSettingGetSuccessEnvelope")
public class CompanysDomainSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "域名配置（DB 路径 20 键 + 控制器 company_id 覆盖；缓存命中路径为缓存键 + 2 默认域名键 + company_id）")
	public CompanysDomainSettingGetDataDoc data;

	/** 字段证据：{@code CompanysDomainSettingService.toCompanyDataMap}（18 键）+ 默认域名 2 键 + 控制器 company_id。列语义见 {@code Companys} 实体。 */
	@Schema(name = "CompanysDomainSettingGetData")
	public static class CompanysDomainSettingGetDataDoc {

		@Schema(description = "公司 id（控制器最后覆盖写入，恒等于 JWT company_id）", example = "1")
		public Long company_id;

		@Schema(description = "公司名称（DB 路径；缓存命中路径无此键）", nullable = true, example = "示例商城")
		public String company_name;

		@Schema(description = "企业 id", nullable = true, example = "")
		public String eid;

		@Schema(description = "ShopEx 通行证 uid", nullable = true, example = "10001")
		public String passport_uid;

		@Schema(description = "公司管理员操作员 id", nullable = true, example = "3")
		public Long company_admin_operator_id;

		@Schema(description = "所属行业", nullable = true, example = "retail")
		public String industry;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "创建时间字符串（yyyy-MM-dd HH:mm:ss 系统时区；created null 时空串）", example = "2023-11-15 06:13:20")
		public String created_date;

		@Schema(description = "授权过期时间（Unix 秒；**键名 camelCase expiredAt**）", nullable = true, example = "2114352000")
		public Long expiredAt;

		@Schema(description = "过期时间字符串（yyyy-MM-dd HH:mm:ss；expiredAt null 时空串）", example = "2037-01-01 00:00:00")
		public String expiredAt_date;

		@Schema(description = "是否禁用（null 归 false）", example = "false")
		public Boolean is_disabled;

		@Schema(description = "第三方特殊字段存储（**库 JSON 文本原样字符串**，未解码）", nullable = true, example = "{}")
		public String third_params;

		@Schema(description = "导购员数量（库默认 20）", nullable = true, example = "20")
		public Integer salesman_limit;

		@Schema(description = "是否开启 PC 模板（1 开启 / 2 不开启；库默认 1）", nullable = true, example = "1")
		public Integer is_open_pc_template;

		@Schema(description = "是否开启域名配置（1 开启 / 2 不开启；库默认 2）", nullable = true, example = "2")
		public Integer is_open_domain_setting;

		@Schema(description = "H5 自定义域名（库值原样；缓存命中时为保存接口写入的 strip 后主机名）", nullable = true, example = "m1.yuanyuanke.cn")
		public String h5_domain;

		@Schema(description = "PC 自定义域名（同 h5_domain 规则）", nullable = true, example = "s1.yuanyuanke.cn")
		public String pc_domain;

		@Schema(description = "菜单类型（2 b2c / 3 platform / 4 standard / 5 in_purchase；库默认 3）", nullable = true, example = "3")
		public Integer menu_type;

		@Schema(
				description = "H5 默认域名（恒有：\"m\"+companyId+配置 ecshopx.companys.domain.h5-domain-suffix，缺省 .yuanyuanke.cn）",
				example = "m1.yuanyuanke.cn")
		public String h5_default_domain;

		@Schema(
				description = "PC 默认域名（恒有：\"s\"+companyId+配置 pc-domain-suffix，缺省 .yuanyuanke.cn）",
				example = "s1.yuanyuanke.cn")
		public String pc_default_domain;
	}
}