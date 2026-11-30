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
 * 仅 OpenAPI 文档；保存医药行业设置成功信封，对应
 * {@code ApiResult.ok(CompanysPharmaIndustrySettingSaveService.save(...))}：
 * data 恒 2 键（is_pharma_industry 原样回显 / use_third_party_system 归一字符串）
 * + 条件第 3 键 kuaizhen580（仅 use_third_party_system=kuaizhen580 且配置非空时，9 键 snake 行）。
 */
@Schema(name = "CompanysPharmaIndustrySettingSaveSuccessEnvelope")
public class CompanysPharmaIndustrySettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 2 键 + 条件 kuaizhen580，CompanysPharmaIndustrySettingSaveData）")
	public CompanysPharmaIndustrySettingSaveDataDoc data;

	@Schema(name = "CompanysPharmaIndustrySettingSaveData")
	public static class CompanysPharmaIndustrySettingSaveDataDoc {

		@Schema(description = "是否医药行业（入参原样回显：布尔/数值/字符串）", example = "true")
		public Object is_pharma_industry;

		@Schema(description = "第三方系统标识（trim 归一字符串；未传/空白为 \"\"）", example = "kuaizhen580")
		public String use_third_party_system;

		@Schema(description = "快诊 580 关联行（条件键：仅 kuaizhen580 upsert 分支返回，恒 9 键）")
		public CompanysPharmaIndustryKuaizhen580RowDoc kuaizhen580;
	}

	@Schema(name = "CompanysPharmaIndustryKuaizhen580Row")
	public static class CompanysPharmaIndustryKuaizhen580RowDoc {

		@Schema(description = "关联行 ID（company_rel_kuaizhen.id）", example = "1")
		public Long id;

		@Schema(description = "公司 ID（JWT company_id）", example = "100")
		public Long company_id;

		@Schema(description = "580 clientId（trim 后）", example = "kz-client-001")
		public String client_id;

		@Schema(description = "580 clientSecret（trim 后）", example = "kz-secret-abc")
		public String client_secret;

		@Schema(description = "上线标记（0/1；ecshopx.is-dev-mode=true 时 0，否则 1）", example = "1")
		public Integer online;

		@Schema(description = "启用标记（0/1；新建恒 1，更新保留原值）", example = "1")
		public Integer is_open;

		@Schema(description = "580 门店 Id（long）", example = "12345")
		public Long kuaizhen_store_id;

		@Schema(description = "创建时间（Unix 秒；更新分支保留原值）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;
	}
}