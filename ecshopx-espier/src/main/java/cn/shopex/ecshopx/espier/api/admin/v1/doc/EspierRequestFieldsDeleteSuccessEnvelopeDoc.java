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
 * 仅 OpenAPI 文档；删除配置的请求字段成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ConfigRequestFieldsController:522-524）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code ConfigRequestFieldsApplicationService.deleteForChiefApplyField}（:623-652）行不存在 → 幂等返回；非默认项 → DELETE 行 + 删 Redis prevention 键；控制器固定 status:true。
 * 副作用：DELETE config_request_fields 行 + 删 Redis prevention 缓存（仅非默认项且行存在）。@Activated(routeAlias="espier.config.request_fields.delete")。
 */
@Schema(name = "EspierRequestFieldsDeleteSuccessEnvelope")
public class EspierRequestFieldsDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public EspierRequestFieldsDeleteDataDoc data;

	@Schema(name = "EspierRequestFieldsDeleteData")
	public static class EspierRequestFieldsDeleteDataDoc {

		@Schema(description = "固定 true（行不存在也 true，幂等）", example = "true")
		public Boolean status;
	}
}