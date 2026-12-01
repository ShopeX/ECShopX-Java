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
import java.util.List;

/**
 * 仅 OpenAPI 文档；配置的请求字段列表行（list 元素）。
 * 证据：{@code ConfigRequestFieldsApplicationService.entityToRowMap}（:894-913，16 基础键）+ {@code handleData}（:915-984）追加
 * field_type_desc/created_desc/updated_desc/is_must_start_required/is_default/module_type_desc，validate_condition 解析为数组；
 * {@code makeFieldTypeContent}（:993-1065）追加 range/radio_list。is_open/is_required/is_edit/is_preset/field_type 归一 int。
 */
@Schema(name = "EspierRequestFieldsListRow")
public class EspierRequestFieldsListRowDoc {

	@Schema(description = "配置字段主键 ID", example = "1")
	public Integer id;

	@Schema(description = "公司 ID", example = "1")
	public Integer company_id;

	@Schema(description = "门店 ID（0 表示平台创建）", example = "0")
	public Integer distributor_id;

	@Schema(description = "模块类型（1 会员个人信息 / 2 团长信息）", example = "1")
	public Integer module_type;

	@Schema(description = "字段标识名称（默认项可被配置名覆盖；多语言切片）", example = "手机号")
	public String label;

	@Schema(description = "字段键名（如 mobile/truename）", example = "mobile")
	public String key_name;

	@Schema(description = "是否预设（0/1）", example = "1")
	public Integer is_preset;

	@Schema(description = "是否开启（0/1）", example = "1")
	public Integer is_open;

	@Schema(description = "是否必填（0/1）", example = "1")
	public Integer is_required;

	@Schema(description = "是否可编辑（0/1）", example = "1")
	public Integer is_edit;

	@Schema(description = "字段类型（1 文本/2 数字/3 日期/4 单选/5 多选/6 手机号/7 图片）", example = "1")
	public Integer field_type;

	@Schema(description = "校验条件（解析自 JSON 字符串；空 → []）")
	public List<Object> validate_condition;

	@Schema(description = "必填提示文案", example = "请填写手机号")
	public String alert_required_message;

	@Schema(description = "校验提示文案", example = "手机号格式不正确")
	public String alert_validate_message;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "字段类型描述（FIELD_TYPE_MAP；field_type 非空时存在）", example = "文本")
	public String field_type_desc;

	@Schema(description = "范围（默认 []；数字/日期类型为 {start,end} 对象，非数字端为 null）", example = "[]")
	public Object range;

	@Schema(description = "选项列表（默认 []；单选/多选类型为 [{key,value,label,is_checked}]）")
	public List<Object> radio_list;

	@Schema(description = "创建时间格式化（yyyy-MM-dd HH:mm:ss；created 非空时存在）", example = "2023-11-15 06:13:20")
	public String created_desc;

	@Schema(description = "更新时间格式化（yyyy-MM-dd HH:mm:ss；updated 非空时存在）", example = "2023-11-15 06:13:20")
	public String updated_desc;

	@Schema(description = "是否必须开启且必填（0/1；key_name 在必须列表时 1）", example = "0")
	public Integer is_must_start_required;

	@Schema(description = "是否默认配置项（0/1；key_name 在默认配置时 1）", example = "1")
	public Integer is_default;

	@Schema(description = "模块类型描述（MODULE_TYPE_MAP；module_type 存在时追加）", example = "会员个人信息")
	public String module_type_desc;
}