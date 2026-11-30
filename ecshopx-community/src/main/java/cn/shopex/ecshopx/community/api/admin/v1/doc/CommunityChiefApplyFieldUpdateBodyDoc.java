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
 * 仅 OpenAPI 文档；修改团长申请配置字段请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommunityChiefApplyFieldsController.update}（同 create 校验）→
 * {@code ConfigRequestFieldsApplicationService.updateInfo}：**仅更新 label/field_type/validate_condition/
 * alert_required_message（+条件 alert_validate_message）**；is_open/is_required/is_edit/key_name 入参不生效。
 */
@Schema(
		name = "CommunityChiefApplyFieldUpdateBody",
		description =
				"修改配置字段请求体（11 个被读取键；label/field_type/alert_required_message 必填；"
						+ "field_type=4/5 时 radio_list 必填；is_open/is_required/is_edit/key_name 入参不生效；"
						+ "JSON 时同名 query 与 body 等价、body 优先）")
public class CommunityChiefApplyFieldUpdateBodyDoc {

	@Schema(
			description =
					"字段名称（trim 后非空，否则「字段信息必填！」HTTP 200+422；同模块+店铺下与其他行重名报"
							+ "「操作失败！该模块下【{label}】已存在！」；**不做预置名覆盖**，预置 key 行回显仍用配置名）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "紧急联系人电话")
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
			example = "请填写紧急联系人电话")
	public String alert_required_message;

	@Schema(
			description = "校验失败提示文案（可选；**键出现且非 null 才更新**，否则保持库值）",
			example = "格式不正确")
	public String alert_validate_message;

	@Schema(
			description =
					"取值范围（仅 field_type=2/3 生效：{start,end} 对象或数组；**每次更新按本次入参重建 validate_condition**，"
							+ "未传则清空为 []）",
			example = "{\"start\":\"1\",\"end\":\"100\"}")
	public Object range;

	@Schema(
			description =
					"选项列表（field_type=4/5 时必填：对象数组，每项 label/is_checked 非 null；"
							+ "缺失/非法报「操作失败！验证的数据格式有误！」HTTP 200+422；value 按下标重写；未传则清空）",
			example = "[{\"label\":\"男\",\"is_checked\":0},{\"label\":\"女\",\"is_checked\":0}]")
	public List<Object> radio_list;

	@Schema(
			description =
					"店铺 id（**仅 distributor JWT 读取**：宽松整数解析，缺失/非法按 0；非 distributor JWT 恒 0；参与行定位）",
			example = "12")
	public Object distributor_id;

	@Schema(description = "是否开启（**本接口不生效**：updateInfo 不更新该列，开关请走 switch 接口）", example = "1")
	public Object is_open;

	@Schema(description = "是否必填（**本接口不生效**，同 is_open）", example = "1")
	public Object is_required;

	@Schema(description = "是否可编辑（**本接口不生效**，同 is_open）", example = "1")
	public Object is_edit;

	@Schema(description = "字段 key（**本接口不生效**：updateInfo 不更新 key_name，也不做预置匹配）", example = "")
	public String key_name;
}