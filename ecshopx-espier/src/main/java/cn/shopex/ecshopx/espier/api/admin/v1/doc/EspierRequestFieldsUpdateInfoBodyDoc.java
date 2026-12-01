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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新配置的请求字段内容请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ConfigRequestFieldsController.updateInfo}（:604-651）merged(query+body，body 覆盖) →
 * id parseUpdateInfoIdFromMerged（:653-682，缺失/null/空白 → 0，Number/String 钳位 int；0 无匹配行 → 422）；
 * label 必填且 ≤50 码点（「字段信息必填且长度不能超过50个字符！」）；field_type 必填且在 FIELD_TYPE_MAP（「字段信息格式有误！」）；
 * alert_required_message 必填非空白（「提示信息必填」）。
 * {@code ConfigRequestFieldsApplicationService.updateInfo}（:574-618）另读 distributor_id（缺省 0）、
 * alert_validate_message（仅键存在且非 null 时更新）；{@code makeValidateCondition}（:737-748）按 field_type 读 range（2/3）或 radio_list（4/5）。
 * 不读 is_open/is_required/is_edit/key_name/module_type（module_type 取自行数据；开关走 /request_fields/switch）。
 * company_id 由 Operator JWT 注入（extractCompanyId 不允许 0：user 缺失 → 422「未登录」，company_id 缺失 → 422「无法获取公司ID」，非请求字段）。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierRequestFieldsUpdateInfoBody",
		description = "更新配置的请求字段内容请求体（id/label/field_type/alert_required_message 必填；其余可选）")
public class EspierRequestFieldsUpdateInfoBodyDoc {

	@Schema(
			description = "配置字段主键 ID（字符串或数字，钳位 int；缺失/null/空白 → 0 → 无匹配行 422「操作失败！不存在该数据！」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object id;

	@Schema(
			description = "字段标识名称（必填；trim 后非空白且 ≤50 码点，否则 422「字段信息必填且长度不能超过50个字符！」；同模块重复 → 422「操作失败！该模块下【%s】已存在！」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "手机号")
	public String label;

	@Schema(
			description = "字段类型（必填整数且在 FIELD_TYPE_MAP：1 文本/2 数字/3 日期/4 单选/5 多选/6 手机号/7 图片；否则 422「字段信息格式有误！」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "6")
	public Integer field_type;

	@Schema(
			description = "必填提示文案（必填；trim 后非空白，否则 422「提示信息必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "请填写手机号")
	public String alert_required_message;

	@Schema(
			description = "门店 ID（可选；缺省 0 表示平台配置；intVal 解析，参与行匹配）",
			example = "0")
	public Integer distributor_id;

	@Schema(
			description = "校验提示文案（可选；仅键存在且非 null 时更新，否则保留原值）",
			example = "手机号格式不正确")
	public String alert_validate_message;

	@Schema(
			description =
					"取值范围（仅 field_type=2 数字 / 3 日期时读取；多态：{start,end} 对象，或 [{start,end}] 数组，或无 start/end 键的对象映射（遍历其值）。"
							+ "每段归一为 {value:\"start,end\",label:\"取值范围\",is_checked:0}；其余类型忽略并写空数组）",
			example = "{\"start\":\"1\",\"end\":\"100\"}")
	public Object range;

	@ArraySchema(
			schema = @Schema(implementation = EspierRequestFieldsCreateRadioOptionDoc.class),
			arraySchema =
					@Schema(
							description =
									"选项列表（仅 field_type=4 单选 / 5 多选时读取；必须为数组，每元素 label、is_checked 非 null，否则 422「操作失败！验证的数据格式有误！」；value 由服务端按下标覆盖）"))
	public List<EspierRequestFieldsCreateRadioOptionDoc> radio_list;
}