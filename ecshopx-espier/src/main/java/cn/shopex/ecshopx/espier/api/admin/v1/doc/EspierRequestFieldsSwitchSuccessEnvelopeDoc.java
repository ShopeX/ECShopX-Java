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
 * 仅 OpenAPI 文档；更新配置的请求字段开关成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ConfigRequestFieldsController.updateSwitch 末尾）。data 恒 1 键 status=true（boolean；id ≤0 跳过更新也返回 true）。
 * 证据：{@code ConfigRequestFieldsApplicationService.updateSwitch}（:524-572）UPDATE 开关列 + updated，
 * is_preset 按默认配置重算 + 删 Redis prevention 缓存。
 * @Activated(routeAlias="espier.config.request_fields.switch")。
 */
@Schema(name = "EspierRequestFieldsSwitchSuccessEnvelope")
public class EspierRequestFieldsSwitchSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public EspierRequestFieldsSwitchDataDoc data;

	@Schema(name = "EspierRequestFieldsSwitchData")
	public static class EspierRequestFieldsSwitchDataDoc {

		@Schema(description = "操作是否成功（固定 true；id ≤0 幂等无操作也为 true）", example = "true")
		public Boolean status;
	}
}