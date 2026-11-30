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
 * 仅 OpenAPI 文档；设置当前企业的基础设置成功信封，对应
 * {@code ApiResult.ok(CompanyBaseSettingService.upsertCompanySetting(...))}：
 * data=更新/插入后**重查行** toApiMap 9 键（与 GET 全量路径同构）。
 */
@Schema(name = "CompanysCompanyBaseSettingSaveSuccessEnvelope")
public class CompanysCompanyBaseSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后基础设置（重查行 9 键）")
	public CompanysCompanyBaseSettingSaveDataDoc data;

	@Schema(name = "CompanysCompanyBaseSettingSaveData")
	public static class CompanysCompanyBaseSettingSaveDataDoc {

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "社区相关设置（JSON 解析对象；空/解析失败 null）", nullable = true, example = "{\"community_switch\":1}")
		public Object community_config;

		@Schema(
				description = "提现支持银行类型（JSON 解析对象并剔除 groupskf/pintuan；空/失败 null）",
				nullable = true,
				example = "{\"bank_list\":[\"ICBC\",\"CCB\"]}")
		public Object withdraw_bank;

		@Schema(description = "客服电话（库值原样）", nullable = true, example = "400-000-0000")
		public String consumer_hotline;

		@Schema(description = "客服开关（int；null 归 0）", example = "1")
		public Integer customer_switch;

		@Schema(description = "发票相关设置（本接口不可改；JSON 解析对象，空/失败 null）", nullable = true, example = "{\"fapiao_type\":\"normal\"}")
		public Object fapiao_config;

		@Schema(description = "发票开关（本接口不可改；int；null 归 0）", example = "0")
		public Integer fapiao_switch;

		@Schema(description = "创建时间（Unix 秒；插入时服务端生成）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；每次保存刷新）", nullable = true, example = "1700086400")
		public Integer updated;
	}
}