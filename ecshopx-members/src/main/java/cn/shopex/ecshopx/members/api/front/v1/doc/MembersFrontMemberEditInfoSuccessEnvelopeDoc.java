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
 * 仅 OpenAPI 文档；H5 会员编辑信息成功信封（标准 ApiResult，front MembersController.getMemberEditInfo）。
 * 证据：{@code WxappMemberEditInfoService.getMemberEditInfo}——data 恒 2 键 info/registerSetting。
 * info：members_info 未命中 → []；命中 → 19 键基础行（toMembersInfoForMemberEditInfoBaseMap；username 解密；
 * other_params 空形态归一 "[]"；配置开启且值非空的键 JSON 解码；habbit 归一为选中项名数组）。
 * registerSetting：espier 会员字段配置归一（每 entry 4 键 name/element_type/is_open/is_required +
 * checkbox/select 条件键 items）；**配置空时兜底 username 必填项**。
 * 只读 + 配置缓存重建/初始化副作用（同会员配置端点）。
 */
@Schema(name = "MembersFrontMemberEditInfoSuccessEnvelope")
public class MembersFrontMemberEditInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "编辑信息（恒 info/registerSetting 2 键）")
	public MembersFrontMemberEditInfoDataDoc data;

	@Schema(name = "MembersFrontMemberEditInfoData")
	public static class MembersFrontMemberEditInfoDataDoc {

		@Schema(description = "**双形态**：members_info 未命中 → []；命中 → 19 键基础行",
				oneOf = {MembersFrontMemberEditInfoRowDoc.class})
		public Object info;

		@Schema(description = "字段配置（**动态键 Map**：键=key_name，值=entry 4 键+条件 items；配置空兜底 username；真实样例见 example）",
				additionalPropertiesSchema = MembersFrontMemberEditInfoSettingEntryDoc.class,
				example = "{\"username\":{\"name\":\"姓名\",\"element_type\":\"input\",\"is_open\":true,\"is_required\":true},"
						+ "\"habbit\":{\"name\":\"爱好\",\"element_type\":\"checkbox\",\"is_open\":true,\"is_required\":false,"
						+ "\"items\":[{\"name\":\"运动\",\"ischecked\":false}]}}")
		public Object registerSetting;
	}

	@Schema(name = "MembersFrontMemberEditInfoRow", description = "会员编辑基础行（19 键；username 解密明文）")
	public static class MembersFrontMemberEditInfoRowDoc {

		@Schema(description = "会员 user_id", example = "99")
		public Long user_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "用户名（解密明文；null → \"\"）", example = "小明")
		public String username;

		@Schema(description = "姓名（可 null）", nullable = true)
		public String name;

		@Schema(description = "头像（可 null）", nullable = true)
		public String avatar;

		@Schema(description = "性别（null → 0）", example = "0")
		public Integer sex;

		@Schema(description = "生日（可 null；配置开启且非空时 JSON 解码）", nullable = true)
		public Object birthday;

		@Schema(description = "地址（可 null）", nullable = true)
		public Object address;

		@Schema(description = "邮箱（可 null）", nullable = true)
		public Object email;

		@Schema(description = "行业（可 null）", nullable = true)
		public Object industry;

		@Schema(description = "收入（可 null）", nullable = true)
		public Object income;

		@Schema(description = "学历（可 null）", nullable = true)
		public Object edu_background;

		@Schema(description = "爱好（**配置开启且非空时归一为选中项名字符串数组**；否则原串/解码值）", example = "[\"运动\"]")
		public Object habbit;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Long updated;

		@Schema(description = "是否已消费（Boolean）", example = "false")
		public Boolean have_consume;

		@Schema(description = "扩展字段（空形态归一 \"[]\" 字符串；配置开启且非空时 JSON 解码）", example = "[]")
		public Object other_params;

		@Schema(description = "DM CRM 会员 ID", nullable = true)
		public String dm_member_id;

		@Schema(description = "DM CRM 卡号", nullable = true)
		public String dm_card_no;
	}

	@Schema(name = "MembersFrontMemberEditInfoSettingEntry",
			description = "字段配置 entry（归一 4 固定键 + checkbox/select 条件键 items）")
	public static class MembersFrontMemberEditInfoSettingEntryDoc {

		@Schema(description = "字段显示名（null → \"\"）", example = "姓名")
		public String name;

		@Schema(description = "元素类型（input/numeric/date/select/checkbox/mobile/image；null → \"\"）", example = "input")
		public String element_type;

		@Schema(description = "是否开启（宽松 Boolean 归一）", example = "true")
		public Boolean is_open;

		@Schema(description = "是否必填（宽松 Boolean 归一）", example = "true")
		public Boolean is_required;

		@Schema(description = "选项（**条件键：element_type=checkbox → [{name,ischecked}]；select → label 字符串数组**；其他类型无此键）",
				example = "[{\"name\":\"运动\",\"ischecked\":false}]")
		public Object items;
	}
}
