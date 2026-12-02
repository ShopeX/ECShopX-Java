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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；获取会员注册项成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * MembersController.getMemberRegItems:225-253）。data 恒 3 键：
 * setting（**动态键对象**：键=member_info 模块 is_open 配置字段 key_name〔如 habbit〕，值=MembersMemberRegSettingEntry）、
 * registerSettingStatus（布尔，固定 true）、content_agreement（member_register 注册协议 content 字符串，缺省 ""）。
 * 证据：{@code AdminMemberRegisterSettingService.getMemberRegItems}（:88-105）+
 * {@code ConfigRequestFieldsApplicationService.loadMemberRegisterSettingByKeyNameForAdmin}（:1244-1309，Redis 防击穿缓存）+
 * {@code ShopProtocolSetService.get}（:104-141，协议 Redis hash，缺省回源 protocol_update_log）。
 * 语言由 CountryCodeLocaleFilter（query country_code 优先，回落 Accept-Language）决定切片与缓存键。
 * 失败（均嵌入 422）：参数 company_id 错误（int 溢出）/ 配置字段数据解析失败 / 操作失败！缓存时间必须大于0秒（防御）。
 * 副作用：只读 + checkIsNeedInit 默认配置初始化检查 + Redis 缓存/锁写入。@Activated(routeAlias="member.register.get")。
 */
@Schema(name = "MembersMemberRegSettingSuccessEnvelope")
public class MembersMemberRegSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "注册项数据（恒 3 键）")
	public MembersMemberRegSettingDataDoc data;

	/** data（恒 3 键）。证据：AdminMemberRegisterSettingService.getMemberRegItems:93-104。 */
	@Schema(name = "MembersMemberRegSettingData")
	public static class MembersMemberRegSettingDataDoc {

		@Schema(
				description = "注册字段配置（**动态键**：键=配置字段 key_name，值=MembersMemberRegSettingEntry；"
						+ "无开启字段 → {}。证据：buildMemberRegisterSettingByKeyNameCore:1483-1520）",
				example = "{\"habbit\":{\"name\":\"爱好\",\"element_type\":\"checkbox\",\"is_open\":true,\"is_required\":false,"
						+ "\"items\":[{\"name\":\"阅读\",\"ischecked\":false}]}}")
		public Map<String, MembersMemberRegSettingEntryDoc> setting;

		@Schema(description = "注册设置状态（固定布尔 true）", example = "true")
		public Boolean registerSettingStatus;

		@Schema(description = "注册协议内容（member_register content；未设置 → \"\"）", example = "")
		public String content_agreement;
	}
}