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

/**
 * 仅 OpenAPI 文档；设置会员注册项请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersController.setMemberRegItems}（:191-225）merged=query+body（body 覆盖）+
 * {@code AdminMemberRegisterSettingService.setMemberRegItems}（:153-176）。读取 4 键：
 * content（可选；scalarTruthy〔非 null/非空串且非"0"/非 0 数字/非空集合/非 false Boolean〕→ **协议分支**：
 * 写 Redis memberRegAgreementSetting + updateMemberRegisterFromAdmin 协议更新，**不写 setting**）、
 * country_code（可选；协议分支语言，null/""/"0" → 缺省 zh-CN）、
 * registerSettingStatus（可选；Boolean true 或字符串 "true" → true，否则 false）、
 * setting（可选；**动态键对象**〔键=配置字段 key_name〕或数组；normalizeSettingRoot/normalizeRegItemMap：
 * is_open/is_required 缺省/null → true，仅字符串 "false"（trim 精确）或数字 0 → false，**其余含 JSON false 均 → true**；
 * items 数组/Map 元素 ischecked 键存在且非 null 时同规则归一；其余键透传）。
 * 双通道：query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersMemberRegSetBody",
		description = "设置会员注册项请求体（4 键均可选；content 有效走协议分支，否则写 setting）")
public class MembersMemberRegSetBodyDoc {

	@Schema(description = "注册协议 HTML（可选；有效值 → 协议分支：写协议缓存与协议更新，不写 setting；空串/\"0\"/0/false 不触发）",
			example = "<p>注册协议内容</p>")
	public String content;

	@Schema(description = "协议语言（可选；仅协议分支生效；null/\"\"/\"0\" → 缺省 zh-CN）", example = "zh-CN")
	public String country_code;

	@Schema(description = "注册设置状态（可选；Boolean true 或字符串 \"true\" → true，否则 false）", example = "true")
	public Boolean registerSettingStatus;

	@Schema(description = "注册字段配置（可选；**动态键对象**：键=配置字段 key_name，值含 is_open/is_required/items 等；"
			+ "is_open/is_required 缺省 → true，仅字符串 \"false\"/数字 0 → false（JSON false 仍归一 true）；"
			+ "items 元素 ischecked 同规则；也接受数组形态）",
			example = "{\"habbit\":{\"name\":\"爱好\",\"element_type\":\"checkbox\",\"is_open\":true,\"is_required\":false,"
					+ "\"items\":[{\"name\":\"阅读\",\"ischecked\":false}]}}")
	public Object setting;
}