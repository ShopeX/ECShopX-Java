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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 会员配置成功信封（标准 ApiResult，front MembersController.getRegSetting）。
 * 证据：{@code WxappMemberRegSettingService.getRegSetting} → espier
 * {@code ConfigRequestFieldsApplicationService.loadWxappMemberRegSettingByKeyName}——
 * **data 双形态**：is_edite_page 非真值 → **data=[]（空数组）**；真值 → **动态键 Map**：
 * 键=config_request_fields.key_name（会员信息字段，如 birthday/sex/industry/income/edu_background/habbit 及自定义 md5 键；
 * 键集运行时由租户配置决定），值=字段配置 entry（13 键，见 MembersFrontRegSettingEntry）。
 * 仅 is_open=true 行；Redis 60s 缓存 + 防击穿锁；**配置行数不符时自动初始化默认字段（写库副作用）**。
 * 真实样例见 200 success example。
 */
@Schema(name = "MembersFrontRegSettingSuccessEnvelope")
public class MembersFrontRegSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**双形态**：is_edite_page 非真值 → []；真值 → {key_name:entry} 动态键 Map（键集租户配置决定；值 schema=MembersFrontRegSettingEntry 13 键，真实样例见 example）",
			additionalPropertiesSchema = MembersFrontRegSettingEntryDoc.class,
			example = "{\"birthday\":{\"name\":\"生日\",\"key\":\"birthday\",\"is_open\":true,\"is_required\":false,\"is_edit\":true,\"is_default\":true,"
					+ "\"element_type\":\"date\",\"field_type\":3,\"required_message\":\"\",\"validate_message\":\"\","
					+ "\"range\":{\"start\":\"1900\",\"end\":\"2026\"},\"select\":[],\"checkbox\":[]}}")
	public Object data;

	@Schema(name = "MembersFrontRegSettingEntry",
			description = "字段配置 entry（toSettingFormatFromHandledRow wxapp H5 形态，恒 13 键）")
	public static class MembersFrontRegSettingEntryDoc {

		@Schema(description = "字段显示名（label，多语言覆盖）", example = "生日")
		public String name;

		@Schema(description = "字段键名（=外层 Map 键）", example = "birthday")
		public String key;

		@Schema(description = "是否开启（Boolean；本端点仅返回 true 行）", example = "true")
		public Boolean is_open;

		@Schema(description = "是否必填（Boolean）", example = "false")
		public Boolean is_required;

		@Schema(description = "是否可编辑（Boolean）", example = "true")
		public Boolean is_edit;

		@Schema(description = "是否预设字段（Boolean，is_preset 转换）", example = "true")
		public Boolean is_default;

		@Schema(description = "元素类型（input/numeric/date/select/checkbox/mobile/image；field_type 映射，未知 → input）", example = "date")
		public String element_type;

		@Schema(description = "字段类型（1 文本/2 数字/3 日期/4 单选/5 多选/6 手机号/7 图片）", example = "3")
		public Integer field_type;

		@Schema(description = "必填提示文案（缺省空串）", example = "")
		public String required_message;

		@Schema(description = "校验提示文案（缺省空串）", example = "")
		public String validate_message;

		@Schema(description = "取值范围（**field_type=2/3 时为 {start,end} 对象**，非数字端 null；其他类型恒 []；无配置 {} 或 []）",
				example = "{\"start\":\"1900\",\"end\":\"2026\"}")
		public Object range;

		@Schema(description = "单选选项（**field_type=4 时**：radio_list 键 0..n-1 连续 → 纯 label 字符串数组；否则 {value:label} Map；其他类型恒 []）",
				example = "[]")
		public Object select;

		@Schema(description = "多选选项（**field_type=5 时**：[{name,ischecked}] 数组；其他类型恒 []）")
		public List<MembersFrontRegSettingCheckboxItemDoc> checkbox;
	}

	@Schema(name = "MembersFrontRegSettingCheckboxItem")
	public static class MembersFrontRegSettingCheckboxItemDoc {

		@Schema(description = "选项名（radio_list.label）", example = "运动")
		public String name;

		@Schema(description = "是否默认选中（is_checked != 0）", example = "false")
		public Boolean ischecked;
	}
}
