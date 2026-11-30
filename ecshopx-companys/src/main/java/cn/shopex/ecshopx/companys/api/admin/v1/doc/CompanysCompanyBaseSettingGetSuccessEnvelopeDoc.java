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
 * 仅 OpenAPI 文档；获取当前企业的基础设置成功信封，对应
 * {@code ApiResult.ok(CompanyBaseSettingService.getSetting(companyId, 4 个 query))}：
 * **无 truthy 探测参数** → companys_setting 行 toApiMap 9 键（查无行 data={}）；
 * **任一探测参数 truthy**（trim 非空且非 "0"）→ 仅返回 truthy 探测键子集
 * （community_config/withdraw_bank：已设置 true 否则 []；consumer_hotline：true 否则 ""；customer_switch：int）。
 */
@Schema(name = "CompanysCompanyBaseSettingGetSuccessEnvelope")
public class CompanysCompanyBaseSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "基础设置（全量路径 9 键；探测路径仅 truthy 探测键；查无行且无探测时 {}）")
	public CompanysCompanyBaseSettingGetDataDoc data;

	/** 字段证据：{@code CompanyBaseSettingService.toApiMap}（9 键）；探测分支键语义见各字段描述。列语义见 {@code Setting} 实体。 */
	@Schema(name = "CompanysCompanyBaseSettingGetData")
	public static class CompanysCompanyBaseSettingGetDataDoc {

		@Schema(description = "公司 id（全量路径）", example = "1")
		public Long company_id;

		@Schema(
				description = "社区相关设置（全量路径：库 JSON 解析为对象，空/解析失败 null；**探测路径：已设置 true / 未设置 []**）",
				nullable = true,
				example = "{\"community_switch\":1}")
		public Object community_config;

		@Schema(
				description = "提现支持银行类型（全量路径：JSON 解析对象并**剔除 groupskf/pintuan 两键**，空/失败 null；"
						+ "探测路径：已设置 true / 未设置 []）",
				nullable = true,
				example = "{\"bank_list\":[\"ICBC\",\"CCB\"]}")
		public Object withdraw_bank;

		@Schema(
				description = "客服电话（全量路径：库值原样；探测路径：已设置（非 null）true / 未设置 \"\"）",
				nullable = true,
				example = "400-000-0000")
		public Object consumer_hotline;

		@Schema(description = "客服开关（int；库默认 0；null 归 0；探测路径查无行也归 0）", example = "1")
		public Integer customer_switch;

		@Schema(
				description = "发票相关设置（全量路径：库 JSON 解析为对象，空/解析失败 null；无探测分支）",
				nullable = true,
				example = "{\"fapiao_type\":\"normal\"}")
		public Object fapiao_config;

		@Schema(description = "发票开关（int；库默认 0；null 归 0；全量路径）", example = "0")
		public Integer fapiao_switch;

		@Schema(description = "创建时间（Unix 秒；全量路径）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；全量路径）", nullable = true, example = "1700086400")
		public Integer updated;
	}
}