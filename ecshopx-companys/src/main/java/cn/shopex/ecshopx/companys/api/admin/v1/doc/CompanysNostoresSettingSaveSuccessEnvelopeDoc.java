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
 * 仅 OpenAPI 文档；设置前端店铺展示开关成功信封：
 * {@code ApiResult.ok(Map.of("status", Boolean.TRUE))}，data 恒 {status:true}。
 */
@Schema(name = "CompanysNostoresSettingSaveSuccessEnvelope")
public class CompanysNostoresSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "写分支结果（恒 {status:true}）")
	public CompanysNostoresSettingSaveDataDoc data;

	@Schema(name = "CompanysNostoresSettingSaveData")
	public static class CompanysNostoresSettingSaveDataDoc {

		@Schema(description = "写入成功标记（布尔 true）", example = "true")
		public Boolean status;
	}
}