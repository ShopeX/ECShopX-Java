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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取配置请求字段的配置项成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * ConfigRequestFieldsController:540-541）。data 恒 1 键 switch_first_auth_force_validation（Integer 0/1）。
 * 证据：{@code ConfigRequestFieldsApplicationService.getConfig}（:118-141）读 Redis hash + REQUEST_FIELD_SETTING_DEFAULTS 兜底 + intVal 归一；
 * {@code updateConfig}（:96-115）仅写 REQUEST_FIELD_SETTING_DEFAULTS 内的键，而该常量仅含 switch_first_auth_force_validation（ConfigRequestFieldsConstants:89-91），故 data 仅此一键。
 * 只读 Redis，无写库。@Activated(routeAlias="espier.config.request_field_setting.get")。
 */
@Schema(name = "EspierRequestFieldSettingSuccessEnvelope")
public class EspierRequestFieldSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "配置项（恒 1 键）")
	public EspierRequestFieldSettingDataDoc data;

	@Schema(name = "EspierRequestFieldSettingData")
	public static class EspierRequestFieldSettingDataDoc {

		@Schema(description = "首次授权强制验证开关（0 关 / 1 开；缺省 0；intVal 归一）", example = "0")
		public Integer switch_first_auth_force_validation;
	}
}