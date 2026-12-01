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
 * 仅 OpenAPI 文档；创建配置的请求字段成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * ConfigRequestFieldsController:343-344）。data 为新建字段行对象（24 键，复用列表行 schema）。
 * 证据：{@code ConfigRequestFieldsApplicationService.create}（:442-522）→ createInTransaction（:654-689，entityToRowMap 16 基础键 + 非预设 md5 key_name）
 * → handleData（:915-984）追加 field_type_desc/created_desc/updated_desc/is_must_start_required/is_default/module_type_desc，
 * validate_condition 解析为数组，makeFieldTypeContent（:992-1065）追加 range/radio_list。
 * 副作用：INSERT config_request_fields + 多语言同步 syncAfterInsert + 非预设回写 md5 key_name + 删 Redis prevention 缓存。
 * @Activated(routeAlias="espier.config.request_fields.create")。
 */
@Schema(name = "EspierRequestFieldsCreateSuccessEnvelope")
public class EspierRequestFieldsCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建配置字段行（24 键，与列表行同形）")
	public EspierRequestFieldsListRowDoc data;
}