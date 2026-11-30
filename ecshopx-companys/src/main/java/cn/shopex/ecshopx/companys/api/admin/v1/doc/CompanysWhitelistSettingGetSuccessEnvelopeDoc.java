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
 * 仅 OpenAPI 文档；获取白名单设置状态成功信封，对应
 * {@code ApiResult.ok(WhitelistSettingRedisService.getMergedConfig(companyId, merged))}：
 * data 恒 2 键 {whitelist_status:布尔, whitelist_tips:字符串}。
 * 读归一：status 仅 Boolean true 或字面量 "true"（区分大小写）→true；
 * tips 缺失/null/trim 空 → 默认「登录失败，手机号不在白名单内！」；
 * 无值/解析或 Redis 读取异常静默归 {false, 默认文案}。
 */
@Schema(name = "CompanysWhitelistSettingGetSuccessEnvelope")
public class CompanysWhitelistSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "白名单设置（恒 2 键）")
	public CompanysWhitelistSettingGetDataDoc data;

	@Schema(name = "CompanysWhitelistSettingGetData")
	public static class CompanysWhitelistSettingGetDataDoc {

		@Schema(
				description = "白名单开关（恒布尔：存储值仅 Boolean true 或字面量 \"true\"（区分大小写）→true，"
						+ "其余含 \"1\"/\"TRUE\"/数值/null/缺键/无值/异常→false）",
				example = "false")
		public Boolean whitelist_status;

		@Schema(
				description = "白名单拦截提示语（存储值 String.valueOf 后 trim；缺失/null/空串/无值/异常归默认文案）",
				example = "登录失败，手机号不在白名单内！")
		public String whitelist_tips;
	}
}