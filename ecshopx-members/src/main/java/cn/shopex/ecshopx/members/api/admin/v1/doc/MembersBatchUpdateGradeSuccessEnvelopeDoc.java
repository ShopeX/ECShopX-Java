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
 * 仅 OpenAPI 文档；批量更新等级成功信封（**标准 ApiResult**，{@code ApiResult.ok(echo)}，
 * MembersController.updateGrade:987-988）。**data 为 merged 入参原样回显**（{@code AdminMemberBatchUpdateGradeService.updateGrade}:142 return merged）。
 * 固定已证键 user_ids/grade_id/remarks；其余 merged 透传键（query/form/body）原样回显（动态）。
 * 失败：行查无 → 422「更新的用户不存在！」；更新 0 行 → 422「更新失败，user_id={id}」。
 * 副作用：逐用户 UPDATE members.grade_id + updated + INSERT member_operate_log（operate_type=grade_id，old/new 等级，operater 取自 JWT）。
 * @Activated(routeAlias="member.upate.grade_ids")。
 */
@Schema(name = "MembersBatchUpdateGradeSuccessEnvelope")
public class MembersBatchUpdateGradeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "merged 入参回显（固定 user_ids/grade_id/remarks + 透传键）")
	public MembersBatchUpdateGradeEchoDoc data;

	@Schema(name = "MembersBatchUpdateGradeEcho",
			description = "入参回显：固定 user_ids/grade_id/remarks；其余 merged 键原样透传（动态）")
	public static class MembersBatchUpdateGradeEchoDoc {

		@Schema(description = "用户列表（入参回显；对象数组或 JSON 数组字符串）", example = "[{\"user_id\":1},{\"user_id\":2}]")
		public Object user_ids;

		@Schema(description = "目标会员等级 ID（入参回显）", example = "2")
		public Long grade_id;

		@Schema(description = "备注（入参回显；缺省空串）", example = "批量升级")
		public String remarks;
	}
}