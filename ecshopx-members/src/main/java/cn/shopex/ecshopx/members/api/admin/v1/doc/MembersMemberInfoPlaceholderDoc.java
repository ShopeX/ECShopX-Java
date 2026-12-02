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
 * 仅 OpenAPI 文档；会员信息占位形态（user_id 与 mobile 均未提供时）。
 * 证据：{@code AdminMemberGetMemberInfoService.getMemberInfo}（:91-98）：两键均 unset（null/false/空白/"0"/空集合/空映射/数字 0）→
 * 固定占位 {username:"无", mobile:"无", gradeInfo:""}（3 键，不查库）。
 */
@Schema(name = "MembersMemberInfoPlaceholder", description = "未提供查询键占位（username/mobile=无，gradeInfo=空串）")
public class MembersMemberInfoPlaceholderDoc {

	@Schema(description = "用户名（固定「无」）", example = "无")
	public String username;

	@Schema(description = "手机号（固定「无」）", example = "无")
	public String mobile;

	@Schema(description = "等级信息（固定空字符串）", example = "")
	public String gradeInfo;
}