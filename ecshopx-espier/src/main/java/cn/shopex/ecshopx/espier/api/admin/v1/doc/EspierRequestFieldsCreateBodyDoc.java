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
 * 仅 OpenAPI 文档；创建配置的请求字段请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ConfigRequestFieldsController.create}（:294-345）merged(query+body，body 覆盖) →
 * module_type 必填正整数（parseRequiredPositiveInt「模块类型必填！」）；label 必填且 ≤50 码点（「字段信息必填且长度不能超过50个字符！」）；
 * field_type 必填且在 FIELD_TYPE_MAP（「字段信息格式有误！」）；alert_required_message 必填非空白（「提示信息必填」）；
 * is_open/is_required/is_edit 可选 0/1（validateOptional01）。
 * {@code ConfigRequestFieldsApplicationService.create}（:442-522）另读 key_name（预设匹配，非预设自动生成 md5）、distributor_id（缺省 0）、
 * alert_validate_message；{@code makeValidateCondition}（:737-748）按 field_type 读 range（2 数字/3 日期）或 radio_list（4 单选/5 多选）。
 * company_id 由 Operator JWT 注入（extractCompanyId 不允许 0：user 缺失 → 422「未登录」，company_id 缺失 → 422「无法获取公司ID」，非请求字段）。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierRequestFieldsCreateBody",
		description = "创建配置的请求字段请求体（module_type/label/field_type/alert_required_message 必填；其余可选）")
public class EspierRequestFieldsCreateBodyDoc {

	@Schema(
			description = "模块类型（必填正整数；1 会员个人信息 / 2 社区团购团长信息；缺失/非正整数 → 422「模块类型必填！」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Integer module_type;

	@Schema(
			description = "字段标识名称（必填；trim 后非空白且 ≤50 码点，否则 422「字段信息必填且长度不能超过50个字符！」；预设项可被配置名覆盖）",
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
			description = "字段键名（可选；如 mobile/truename。命中预设配置则用预设名覆盖 label；非预设留空时服务端按 id 生成 md5 键）",
			example = "mobile")
	public String key_name;

	@Schema(
			description = "门店 ID（可选；缺省 0 表示平台创建；intVal 解析）",
			example = "0")
	public Integer distributor_id;

	@Schema(
			description = "是否启用（可选 0/1，Boolean/数字/字符串均可归一；非法 → 422「是否启用的参数有误！」；key_name 在必须列表时强制 1）",
			example = "1")
	public Integer is_open;

	@Schema(
			description = "是否必填（可选 0/1；非法 → 422「是否必填的参数有误！」；key_name 在必须列表时强制 1）",
			example = "1")
	public Integer is_required;

	@Schema(
			description = "是否可修改（可选 0/1；非法 → 422「是否可修改的参数有误！」）",
			example = "1")
	public Integer is_edit;

	@Schema(
			description = "校验提示文案（可选；stringVal，缺省空字符串）",
			example = "手机号格式不正确")
	public String alert_validate_message;

	@Schema(
			description =
					"取值范围（仅 field_type=2 数字 / 3 日期时读取；多态：{start,end} 对象，或 [{start,end}] 数组，或无 start/end 键的对象映射（遍历其值）。"
							+ "每段归一为 {value:\"start,end\",label:\"取值范围\",is_checked:0}；非数字端响应中为 null）",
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