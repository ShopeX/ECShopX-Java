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
 * 仅 OpenAPI 文档；酷家乐路由配置保存成功信封：
 * {@code ApiResult.ok({success:true,message:"保存成功"})}，data 恒 2 键。
 */
@Schema(name = "CompanysKujialeConfigSaveSuccessEnvelope")
public class CompanysKujialeConfigSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 {success:true,message:\"保存成功\"}）")
	public CompanysKujialeConfigSaveDataDoc data;

	@Schema(name = "CompanysKujialeConfigSaveData")
	public static class CompanysKujialeConfigSaveDataDoc {

		@Schema(description = "写入成功标记（布尔 true）", example = "true")
		public Boolean success;

		@Schema(description = "结果文案（固定「保存成功」）", example = "保存成功")
		public String message;
	}
}