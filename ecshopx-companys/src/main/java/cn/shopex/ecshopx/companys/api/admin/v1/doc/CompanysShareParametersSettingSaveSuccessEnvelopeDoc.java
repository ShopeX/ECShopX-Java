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
 * 仅 OpenAPI 文档；保存小程序分享参数设置成功信封，对应
 * {@code ApiResult.ok(ShareParametersSettingRedisService.save(companyId, merged))}：
 * data 恒 1 键 distributor_param_status（归一后布尔回显）。
 * 序列化/Redis 写异常吞掉（仅 log.error）仍返回本信封——回显不保证写入成功。
 */
@Schema(name = "CompanysShareParametersSettingSaveSuccessEnvelope")
public class CompanysShareParametersSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "归一后开关回显（恒 1 键）")
	public CompanysShareParametersSettingSaveDataDoc data;

	@Schema(name = "CompanysShareParametersSettingSaveData")
	public static class CompanysShareParametersSettingSaveDataDoc {

		@Schema(
				description = "分销参数开关（归一后布尔：仅入参 Boolean true → true，其余 false；"
						+ "写异常被吞掉时仍回显，不保证写入成功）",
				example = "true")
		public Boolean distributor_param_status;
	}
}