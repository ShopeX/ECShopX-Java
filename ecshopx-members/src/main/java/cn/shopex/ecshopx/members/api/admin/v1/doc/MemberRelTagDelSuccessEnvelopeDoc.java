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
 * 仅 OpenAPI 文档；删除会员标签关联成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * MemberTagsController.tagsRelUserDel:330）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code MemberTagsRelUserService.tagsRelUserDel}（:51-59）→ {@code MemberRelTagsBatchCreateService.delRelMemberTag}。
 * 副作用：DELETE members_rel_tags 关联（单会员单标签）。@Activated(routeAlias="member.tag.del")。
 */
@Schema(name = "MemberRelTagDelSuccessEnvelope")
public class MemberRelTagDelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public MemberRelTagDelDataDoc data;

	@Schema(name = "MemberRelTagDelData")
	public static class MemberRelTagDelDataDoc {

		@Schema(description = "操作是否成功（固定 true）", example = "true")
		public Boolean status;
	}
}