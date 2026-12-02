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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；会员注册项 setting 条目（每个配置字段 key_name 对应的值，恒 4 键 + 条件 items）。
 * 证据：{@code ConfigRequestFieldsApplicationService.toMemberRegisterSettingEntry}（:1561-1576）——
 * name（label）、element_type（FIELD_TYPE_ELEMENT_MAP：1 input/2 numeric/3 date/4 select/5 checkbox/6 mobile/7 image，缺省 input）、
 * is_open/is_required（boolean）；element_type=checkbox → items=[{name,ischecked}]（radioListToCheckboxItems:1732-1748）；
 * element_type=select → items=value→label map，键恰为 0..n-1 时退化为 label 数组（buildSelectItemsFromRadioList:1579-1619）。
 * 数据源：config_request_fields（module_type=member_info、distributor_id=0、is_open=true、id DESC）+ 多语言切片 + Redis 缓存。
 */
@Schema(name = "MembersMemberRegSettingEntry")
public class MembersMemberRegSettingEntryDoc {

	@Schema(description = "字段显示名（label，多语言切片覆盖）", example = "爱好")
	public String name;

	@Schema(description = "元素类型（input|numeric|date|select|checkbox|mobile|image）", example = "checkbox")
	public String element_type;

	@Schema(description = "是否开启（boolean）", example = "true")
	public Boolean is_open;

	@Schema(description = "是否必填（boolean）", example = "false")
	public Boolean is_required;

	@Schema(description = "选项（**仅 checkbox/select 出现**：checkbox → [{name,ischecked}]；select → value→label map，键恰为 0..n-1 时 label 数组）",
			example = "[{\"name\":\"阅读\",\"ischecked\":false}]")
	public Object items;

	/** checkbox items 元素（恒 2 键）。 */
	@Schema(name = "MembersMemberRegSettingCheckboxItem")
	public static class MembersMemberRegSettingCheckboxItemDoc {

		@Schema(description = "选项名（label）", example = "阅读")
		public String name;

		@Schema(description = "是否默认选中（boolean）", example = "false")
		public Boolean ischecked;
	}
}