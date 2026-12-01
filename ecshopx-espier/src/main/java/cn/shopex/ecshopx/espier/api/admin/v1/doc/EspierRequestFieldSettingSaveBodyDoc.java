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
 * 仅 OpenAPI 文档；设置配置请求字段的配置项请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ConfigRequestFieldsController.updateConfig}（:524-541）merged(query+body) →
 * {@code ConfigRequestFieldsApplicationService.updateConfig}（:92-116）：仅写 REQUEST_FIELD_SETTING_DEFAULTS 内的键（仅 switch_first_auth_force_validation），其余键忽略；module_type 选择模块（缺省 1）。
 * company_id 由 Operator JWT 注入（允许 0，非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierRequestFieldSettingSaveBody",
		description = "设置配置请求字段的配置项请求体（仅 switch_first_auth_force_validation 生效，其余键忽略；module_type 选模块）")
public class EspierRequestFieldSettingSaveBodyDoc {

	@Schema(
			description = "模块类型（可选；query 或 body 等价，body 覆盖；缺省 1=会员个人信息，2=社区团购团长信息）",
			example = "1",
			defaultValue = "1")
	public Integer module_type;

	@Schema(
			description = "首次授权强制验证开关（可选；0 关 / 1 开；唯一持久化键，写入 Redis hash；其余键忽略）",
			example = "0")
	public Object switch_first_auth_force_validation;
}