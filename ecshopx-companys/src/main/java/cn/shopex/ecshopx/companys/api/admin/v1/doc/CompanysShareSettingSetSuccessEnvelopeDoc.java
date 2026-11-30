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
 * 仅 OpenAPI 文档；设置分享设置成功信封，对应
 * {@code ApiResult.ok(Map.of("status", Boolean.TRUE))}：data 恒 1 键 status=true。
 * 注意：{@code saveSingleLangWholeKeyReplace} 的序列化/Redis 写异常被吞掉（仅 log.error），
 * 仍返回本成功信封——status=true 不保证写入成功。
 */
@Schema(name = "CompanysShareSettingSetSuccessEnvelope")
public class CompanysShareSettingSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 1 键）")
	public CompanysShareSettingSetDataDoc data;

	@Schema(name = "CompanysShareSettingSetData")
	public static class CompanysShareSettingSetDataDoc {

		@Schema(description = "固定 true（写异常被吞掉时仍为 true，不保证写入成功）", example = "true")
		public Boolean status;
	}
}