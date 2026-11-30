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
 * 仅 OpenAPI 文档；保存店铺隔离白名单**写分支**成功信封：
 * {@code ApiResult.ok(setOpenDistributorDivided(...))} 返回 {open_distributor_divided:提交原值}
 * （单键包装，值未归一）。读回显分支 data 形态见 {@code CompanysOpenDividedSettingReadSuccessEnvelope}。
 */
@Schema(name = "CompanysOpenDividedSettingSaveSuccessEnvelope")
public class CompanysOpenDividedSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "写分支结果（恒 {open_distributor_divided:提交原值}，未归一）")
	public CompanysOpenDividedSettingSaveDataDoc data;

	@Schema(name = "CompanysOpenDividedSettingSaveData")
	public static class CompanysOpenDividedSettingSaveDataDoc {

		@Schema(
				description = "提交的店铺隔离白名单配置原值（原样回显；规范为对象，内层 status/template_id 等）",
				example = "{\"status\":\"true\",\"template_id\":123}")
		public Object open_distributor_divided;
	}
}