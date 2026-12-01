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

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新配置的请求字段开关请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ConfigRequestFieldsController.updateSwitch}（:580-602）merged(query+body，body 覆盖) →
 * id parseUpdateInfoIdFromMerged（缺失/null/空白 → 0，钳位 int；≤0 跳过服务调用幂等返回 status:true）；
 * type parseSwitchTypeFromMerged（缺失/null/空白 → 0，钳位 int）；switch parseLooseBoolean（null/空白/"false"/"0"/数字 0 → false，其余 → true）。
 * {@code ConfigRequestFieldsApplicationService.updateSwitch}（:524-572）：行不存在 → 422「无法查询到该数据」；
 * type 不在 SWITCH_COLUMN_MAP（{@code ConfigRequestFieldsConstants}:47-52，1 is_open/2 is_required/3 is_edit/4 is_preset）→ 422「操作失败！更新的字段有误！」；
 * 关闭 is_open/is_required 且 key 在「必须开启且必填」列表 → 422「操作失败！该模块下【%s】必须开启且必须是必填！」；
 * is_preset 最终按默认配置重算（type=4 时 switch 值被配置覆盖）。
 * company_id 由 Operator JWT 注入（extractCompanyIdAllowingZero 允许 0，不抛 403/422，非请求字段）；distributor_id 固定 0。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierRequestFieldsSwitchBody",
		description = "更新配置的请求字段开关请求体（id ≤0 幂等无操作；id >0 时 type 必须为 1-4）")
public class EspierRequestFieldsSwitchBodyDoc {

	@Schema(
			description = "配置字段主键 ID（字符串或数字，钳位 int；缺失/null/空白 → 0；≤0 跳过更新幂等返回 status:true；>0 且行不存在 → 422「无法查询到该数据」）",
			example = "1")
	public Object id;

	@Schema(
			description = "开关列（仅 id>0 时读取；1 is_open 是否启用 / 2 is_required 是否必填 / 3 is_edit 是否可修改 / 4 is_preset 是否预设；"
					+ "缺失/非法 → 422「操作失败！更新的字段有误！」；is_preset 最终按默认配置重算）",
			example = "1")
	public Integer type;

	@JsonProperty("switch")
	@Schema(
			name = "switch",
			description = "开关目标值（宽松布尔：null/空白/\"false\"/\"0\"/数字 0 → 关；其余（含 true/1/任意非空字符串）→ 开；"
					+ "关闭 is_open/is_required 时「必须开启且必填」字段 → 422）",
			example = "true")
	public Object switchValue;
}