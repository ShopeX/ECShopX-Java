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
 * 仅 OpenAPI 文档；新增会员成功信封（**标准 ApiResult**，{@code ApiResult.ok(body)}，
 * MembersController.createMember:431）。data 为会员行（29 键）+ gradeInfo（shaped 9 键）+ vipgrade（复用会员信息 vipgrade schema）= 31 键。
 * 证据：{@code AdminMemberCreateMemberService.createMember}（:247-257）：buildCreateMemberSuccessBody + gradeInfo + vipgrade（null → {is_vip:false}）。
 * 副作用（事务）：INSERT members + members_info（随机用户名/密码、Redis 卡号）+ 推广员/门店会员副作用 + 每日活跃 Redis；
 * afterCommit 发布建会员成功事件；注销会员营销判定（member_logout_config.new_rights）。
 * @Activated(routeAlias="member.create")。
 */
@Schema(name = "MembersMemberCreateSuccessEnvelope")
public class MembersMemberCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建会员数据（29 会员键 + gradeInfo + vipgrade）")
	public MembersMemberCreateDataDoc data;

	@Schema(name = "MembersMemberCreateData")
	public static class MembersMemberCreateDataDoc extends MembersMemberCreateRowDoc {

		@Schema(description = "等级信息（shaped 9 键；查无 → {}）")
		public MembersMemberCreateGradeInfoDoc gradeInfo;

		@Schema(description = "付费会员等级（多形态；无等级 → {is_vip:false}；复用会员信息 vipgrade schema）")
		public MembersMemberInfoRowDoc.MembersMemberInfoVipGradeDoc vipgrade;
	}
}