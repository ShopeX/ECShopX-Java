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
 * 仅 OpenAPI 文档；设置配置请求字段的配置项成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ConfigRequestFieldsController:538-540）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code ConfigRequestFieldsApplicationService.updateConfig}（:92-116）写 Redis hash（仅 switch_first_auth_force_validation）；控制器固定 status:true。
 * 副作用：写 Redis hash（hash:ConfigRequestFieldsSetting_{moduleType}_0:{sha1(companyId)}）。@Activated(routeAlias="espier.config.request_field_setting.post")。
 */
@Schema(name = "EspierRequestFieldSettingSaveSuccessEnvelope")
public class EspierRequestFieldSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置结果（恒 1 键）")
	public EspierRequestFieldSettingSaveDataDoc data;

	@Schema(name = "EspierRequestFieldSettingSaveData")
	public static class EspierRequestFieldSettingSaveDataDoc {

		@Schema(description = "固定 true（配置写入完成）", example = "true")
		public Boolean status;
	}
}