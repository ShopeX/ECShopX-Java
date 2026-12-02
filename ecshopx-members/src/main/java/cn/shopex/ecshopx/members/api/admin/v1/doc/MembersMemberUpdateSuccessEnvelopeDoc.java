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
 * 仅 OpenAPI 文档；更新会员信息成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * MembersController.updateMemberInfo:476-478）。data 为 members 主表行（29 键）。
 * 证据：{@code AdminMemberUpdateMemberInfoService.updateMemberInfo}（:51-112）：
 * 行查无 → 422「用户不存在」；disabled/remarks 更新 0 行 → 422「会员不存在」；name 更新 members_info 查无 → 422「未查询到更新数据」。
 * 副作用：UPDATE members（disabled/remarks/updated）+ 新客系统标签 reconcile（disabled 变更时）+ UPDATE members_info（name 加密）。
 * @Activated(routeAlias="member.update")。
 */
@Schema(name = "MembersMemberUpdateSuccessEnvelope")
public class MembersMemberUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后的 members 主表行（29 键）")
	public MembersMemberUpdateRowDoc data;
}