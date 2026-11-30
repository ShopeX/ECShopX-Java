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
 * 仅 OpenAPI 文档；设置当前企业的基础设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.setSetting}（query 首个非空白值 + body 覆盖后取 4 键白名单）→
 * {@code CompanyBaseSettingService.upsertCompanySetting}（存在行 patch / 无行 INSERT；
 * applyPatchToEntity 逐键有效值判断）。
 */
@Schema(
		name = "CompanysCompanyBaseSettingSaveBody",
		description =
				"基础设置请求体（4 键白名单，均可选；键出现才处理；全部缺失时存在行仅刷新 updated、无行插入默认行）")
public class CompanysCompanyBaseSettingSaveBodyDoc {

	@Schema(
			description = "社区相关设置（truthy（非 null/false/0/空串/\"0\"/空集合）才写：Map/List 直接 JSON 序列化；"
					+ "字符串须为 JSON 对象/数组文本否则报「community_config 格式错误」HTTP 200+422；其他类型同报错；"
					+ "非 truthy 值静默忽略）",
			example = "{\"community_switch\":1}")
	public Object community_config;

	@Schema(
			description = "提现支持银行类型（同 community_config 规则；非法报「withdraw_bank 格式错误」；"
					+ "读取时会剔除 groupskf/pintuan 两键）",
			example = "{\"bank_list\":[\"ICBC\",\"CCB\"]}")
	public Object withdraw_bank;

	@Schema(
			description = "客服电话（truthy 才写：String.valueOf 后 trim；非 truthy（空串/\"0\"/0/false）静默忽略，无法清空）",
			example = "400-000-0000")
	public Object consumer_hotline;

	@Schema(
			description = "客服开关（**键出现即处理**：Number 转 int（小数截断）/数字字符串 parseInt；"
					+ "null/Boolean/非数字字符串/其他类型报「customer_switch 格式错误」HTTP 200+422）",
			example = "1")
	public Object customer_switch;
}