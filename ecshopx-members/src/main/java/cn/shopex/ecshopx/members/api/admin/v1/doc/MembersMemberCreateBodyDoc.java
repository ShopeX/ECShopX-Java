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
 * 仅 OpenAPI 文档；新增会员请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MembersController.createMember}（:416-432）merged(query+body，body 覆盖)；
 * {@code AdminMemberCreateMemberService.createMember}（:143-258）仅读 mobile + distributor_id：
 * mobile 必填（trim 后空 → 422「手机号必填」；须匹配 ^1[3456789][0-9]{9}$ 否则 422「请填写正确的手机号」；已存在 → 422「手机号已存在」）；
 * distributor_id 可选（宽松 long 解析：null/空白/非法 → 0）。等级取公司默认等级（缺失 → 422「缺少默认等级」）；
 * 用户名/密码服务端随机生成，卡号 Redis 分配。company_id 由 DualJwtSupport.requireCompanyId 注入（非请求字段）。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "MembersMemberCreateBody",
		description = "新增会员请求体（mobile 必填；distributor_id 可选；其余键忽略）")
public class MembersMemberCreateBodyDoc {

	@Schema(
			description = "手机号（必填；trim 后须匹配 ^1[3456789][0-9]{9}$；空 → 422「手机号必填」；格式错 → 422「请填写正确的手机号」；已存在 → 422「手机号已存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "13800138000")
	public String mobile;

	@Schema(
			description = "门店 ID（可选；宽松 long 解析：null/空白/非法 → 0；用于门店会员副作用）",
			example = "0")
	public Long distributor_id;
}