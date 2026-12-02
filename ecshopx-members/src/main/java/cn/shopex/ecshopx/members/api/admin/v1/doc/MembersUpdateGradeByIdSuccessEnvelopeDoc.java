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
 * 仅 OpenAPI 文档；更新等级（单会员）成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * MembersController.updateGradeById:956-958）。data 为 members 主表行（29 键，复用更新会员信息行 schema）；
 * **mobile 解密为明文**（fixedDecryptLegacyPayload）；source_id/monitor_id/latest_source_id/latest_monitor_id null 保留。
 * 证据：{@code AdminMemberUpdateGradeByIdService.updateGradeById}（:99-121）mapMembersTable + mobile 解密。
 * 失败：行查无 → 422「更新的用户不存在！」；更新 0 行 → 422「更新失败，user_id={id}」。
 * 副作用：UPDATE members.grade_id + updated + INSERT member_operate_log（operate_type=grade_id，old/new 等级，operater 取自 JWT）。
 * @Activated(routeAlias="member.upate.grade_id")。
 */
@Schema(name = "MembersUpdateGradeByIdSuccessEnvelope")
public class MembersUpdateGradeByIdSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后的 members 主表行（29 键；mobile 解密明文）")
	public MembersMemberUpdateRowDoc data;
}