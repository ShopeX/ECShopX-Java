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
 * 仅 OpenAPI 文档；更新会员手机请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersController.updateMobileById}（:731-753）merged(query+body，body 覆盖)；
 * {@code AdminMemberUpdateMobileService.updateMobileById}（:47-139）：
 * newMobile 必填 truthy（normalizeNewMobilePlain:167-221：null/false/数字 0/空白/"0" → null → 422「请填写正确的手机号」；**无正则格式校验**）；
 * user_id 必填正整数（parseUserIdFilter:141-165：null/空白/非正/非整数/小数 → 422「更新的用户不存在！」）；
 * oldMobile 可选（trim 非空 → 附加加密匹配条件）。
 * company_id 由 DualJwtSupport.requireCompanyId 注入（非请求字段）。双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersMemberUpdateMobileBody",
		description = "更新会员手机请求体（newMobile/user_id 必填；oldMobile 可选附加匹配）")
public class MembersMemberUpdateMobileBodyDoc {

	@Schema(
			description = "新手机号（必填 truthy；null/false/数字 0/空白/\"0\" → 422「请填写正确的手机号」；无正则格式校验；加密入库，响应回显明文）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13900139000")
	public String newMobile;

	@Schema(
			description = "会员 user_id（必填正整数；null/空白/非正/非整数/小数 → 422「更新的用户不存在！」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long user_id;

	@Schema(
			description = "旧手机号（可选；trim 非空时作为附加加密匹配条件，不匹配 → 422「更新的用户不存在！」）",
			example = "13800138000")
	public String oldMobile;
}