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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；创建团长申请配置字段请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommunityChiefApplyFieldsController.create}（validateChiefApplyFieldWritePayload）→
 * {@code ConfigRequestFieldsApplicationService.create}（module_type=2 社区团购团长信息）。
 * company_id/module_type 由服务端固定；distributor_id 被解析覆盖（非 distributor JWT 恒 0）。
 */
@Schema(
		name = "CommunityChiefApplyFieldCreateBody",
		description =
				"创建配置字段请求体（11 个被读取键；label/field_type/alert_required_message 必填；"
						+ "field_type=4/5 时 radio_list 必填；distributor_id 仅 distributor JWT 生效；"
						+ "JSON 时同名 query 与 body 等价、body 优先）")
public class CommunityChiefApplyFieldCreateBodyDoc {

	@Schema(
			description =
					"字段名称（trim 后非空，否则「字段信息必填！」HTTP 200+422；同模块+店铺下重名报"
							+ "「操作失败！该模块下【{label}】已存在！」；命中预置字段名时按预置处理并以配置名回显）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "紧急联系人")
	public String label;

	@Schema(
			description =
					"字段类型（整数或数字字符串：1 文本 / 2 数字 / 3 日期 / 4 单选项 / 5 多选项 / 6 手机号 / 7 图片；"
							+ "缺失/非整数/其他值报「字段信息格式有误！」HTTP 200+422）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object field_type;

	@Schema(
			description = "必填提示文案（trim 后非空，否则「提示信息必填」HTTP 200+422）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "请填写紧急联系人")
	public String alert_required_message;

	@Schema(
			description =
					"字段 key（可选：空时按 label 匹配预置字段；命中预置 key 时 label 被配置名覆盖、is_preset=1 且查重；"
							+ "非预置创建后 key_name 被服务端改写为 md5(\"config_request_field_{id}\")）",
			example = "")
	public String key_name;

	@Schema(description = "是否开启（可选；宽松整数：Boolean true→1；**仅解析值 ==1 才为 true**，其他值/缺省为 false）", example = "1")
	public Object is_open;

	@Schema(description = "是否必填（可选；规则同 is_open；「必须开启且必填」预置 key 强制置 1）", example = "1")
	public Object is_required;

	@Schema(description = "是否可编辑（可选；规则同 is_open）", example = "1")
	public Object is_edit;

	@Schema(description = "校验失败提示文案（可选；缺省空串落库）", example = "格式不正确")
	public String alert_validate_message;

	@Schema(
			description =
					"取值范围（仅 field_type=2 数字/3 日期生效：{start,end} 对象或其数组；生成 validate_condition"
							+ "（value=\"start,end\"，label=取值范围，is_checked=0）；其他类型忽略）",
			example = "{\"start\":\"1\",\"end\":\"100\"}")
	public Object range;

	@Schema(
			description =
					"选项列表（**field_type=4 单选/5 多选时必填**：对象数组，每项 label 与 is_checked 键必须非 null"
							+ "（空串合法），可带 key；缺失/非数组/元素非法报「操作失败！验证的数据格式有误！」HTTP 200+422；"
							+ "value 由服务端按下标重写）",
			example = "[{\"label\":\"男\",\"is_checked\":0},{\"label\":\"女\",\"is_checked\":0}]")
	public List<Object> radio_list;

	@Schema(
			description =
					"店铺 id（**仅 distributor JWT 读取**：宽松整数解析，缺失/非法按 0；非 distributor JWT 忽略入参恒 0；"
							+ "决定字段归属与查重范围）",
			example = "12")
	public Object distributor_id;
}