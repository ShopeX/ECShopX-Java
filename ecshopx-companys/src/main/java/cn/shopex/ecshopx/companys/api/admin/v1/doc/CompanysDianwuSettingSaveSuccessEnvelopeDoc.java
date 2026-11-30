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
 * 仅 OpenAPI 文档；保存店务端设置成功信封，对应
 * {@code ApiResult.ok(DianwuSettingRedisService.saveDianwuSetting(...))}：
 * data 恒 {dianwu_show_status:归一化布尔}（写入 Redis 的同值）。
 */
@Schema(name = "CompanysDianwuSettingSaveSuccessEnvelope")
public class CompanysDianwuSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 {dianwu_show_status}）")
	public CompanysDianwuSettingSaveDataDoc data;

	@Schema(name = "CompanysDianwuSettingSaveData")
	public static class CompanysDianwuSettingSaveDataDoc {

		@Schema(description = "已保存的店务端展示开关（归一化布尔）", example = "true")
		public Boolean dianwu_show_status;
	}
}