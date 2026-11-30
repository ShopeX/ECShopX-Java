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
 * 仅 OpenAPI 文档；保存医药行业设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.saveMedicineSetting}（query 首个非空白值 + body 覆盖）→
 * {@code CompanysPharmaIndustrySettingSaveService.save}（读 is_pharma_industry / use_third_party_system /
 * kuaizhen580_config 三键；is_pharma_industry 缺失/null/空白/空集合/空 Map 报「是否为医药行业必填」）。
 */
@Schema(
		name = "CompanysPharmaIndustrySettingSaveBody",
		description = "保存医药行业设置请求体（is_pharma_industry 必填；query 与 body 同名键 body 优先）")
public class CompanysPharmaIndustrySettingSaveBodyDoc {

	@Schema(
			description = "是否医药行业（必填；原样存 Redis：布尔/数值/字符串均可。关闭判定：null/false/0/\"0\"/\"false\"/空白；"
					+ "开启：true/1/\"1\"/\"true\"/非零数值/非数字字符串。关闭时若存在未下架处方药"
					+ "（items is_medicine=1 且 is_prescription=1 且 approve_status≠instock）报"
					+ "「关闭医药行业开关需要下架所有处方药商品」422）",
			example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object is_pharma_industry;

	@Schema(
			description = "第三方系统标识（可选；trim 后字符串，null/空白归一为 \"\"；"
					+ "值为 kuaizhen580 且 kuaizhen580_config 非空时触发快诊 580 关联 upsert）",
			example = "kuaizhen580")
	public String use_third_party_system;

	@Schema(
			description = "快诊 580 配置（条件键：仅 use_third_party_system=kuaizhen580 时读取；"
					+ "接受对象或 JSON 对象字符串两种形态，子键 clientId/clientSecret/storeId 均必填；"
					+ "空白字符串报「kuaizhen580 配置不能为空」，非对象/解析失败/数组报「kuaizhen580 配置格式无效」）")
	public CompanysPharmaIndustryKuaizhen580ConfigDoc kuaizhen580_config;

	@Schema(name = "CompanysPharmaIndustryKuaizhen580Config")
	public static class CompanysPharmaIndustryKuaizhen580ConfigDoc {

		@Schema(description = "580 clientId（必填；空白「请填写580clientId」）", example = "kz-client-001",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public String clientId;

		@Schema(description = "580 clientSecret（必填；空白「请填写580clientSecret」）", example = "kz-secret-abc",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public String clientSecret;

		@Schema(description = "580 门店 Id（必填；trim 后须可解析为 long，否则「请填写580门店Id」）", example = "12345",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public String storeId;
	}
}