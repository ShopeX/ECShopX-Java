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
 * 仅 OpenAPI 文档；获取小程序分享参数设置成功信封（data 为对象形态），对应
 * {@code ApiResult.ok(ShareParametersSettingRedisService.read(companyId))}。
 * 证据：{@code ShareParametersSettingRedisService.read}（:84-109）：
 * Redis 读取异常/缺失/空白 → {distributor_param_status:false}（静默）；
 * 命中对象 → 整 Map 原样透传（写侧 save :68-82 仅写 distributor_param_status 布尔一键，
 * 读侧不归一，遗留/外部写入可引入其余键或其他类型值）。
 * **根非对象/解析失败/convertValue null → read 返回 null**，控制器改走
 * {@code CompanysShareParametersSettingGetSuccessNullEnvelope}（data:null 显式输出）。
 */
@Schema(name = "CompanysShareParametersSettingGetSuccessEnvelope")
public class CompanysShareParametersSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分享参数设置（存储 Map 透传，CompanysShareParametersSettingGetData）")
	public CompanysShareParametersSettingGetDataDoc data;

	@Schema(
			name = "CompanysShareParametersSettingGetData",
			description = "存储 Map 透传：写侧仅 distributor_param_status 一键（布尔），"
					+ "读侧不归一；遗留/外部写入可引入其余键")
	public static class CompanysShareParametersSettingGetDataDoc {

		@Schema(
				description = "分销参数开关（写侧仅写布尔：仅 Boolean.TRUE 归 true，其余 false；"
						+ "Redis 异常/缺失/空白缺省 false；读侧透传不归一）",
				example = "false")
		public Boolean distributor_param_status;
	}
}