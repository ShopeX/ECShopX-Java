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
 * 仅 OpenAPI 文档；获取前端店铺展示开关成功信封，对应
 * {@code ApiResult.ok(NostoresSettingRedisService.readSetting(companyId))}：
 * Redis NostoresSetting:{companyId} **Map 透传**——nostores_status 恒有且归一为布尔
 * （仅字符串 "true" →true；Boolean true/数值/缺失/null 均 false）；其余存储键原样返回
 * （POST writeWholePayload 整 merged map 写入，键名运行时决定）。
 * 无值/空白/解析 null → 仅 {nostores_status:false}；Redis 读取/JSON 解析异常 →
 * ResourceException「无店铺展示设置读写失败」（HTTP 200+422，非静默）。
 */
@Schema(name = "CompanysNostoresSettingGetSuccessEnvelope")
public class CompanysNostoresSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "前端店铺展示设置（nostores_status 恒有；其余键为存储 Map 透传——"
					+ "POST 保存接口整 merged map 原样写入，任意其余键会原样出现在本响应中）")
	public CompanysNostoresSettingGetDataDoc data;

	@Schema(name = "CompanysNostoresSettingGetData")
	public static class CompanysNostoresSettingGetDataDoc {

		@Schema(
				description = "前端店铺展示开关（恒布尔：**仅存储值为字符串 \"true\" 才 true**；"
						+ "Boolean true/数值/其他字符串/缺失/null/无值均 false）",
				example = "false")
		public Boolean nostores_status;
	}
}