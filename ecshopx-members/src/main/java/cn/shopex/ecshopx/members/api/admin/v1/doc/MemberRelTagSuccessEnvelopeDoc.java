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
 * 仅 OpenAPI 文档；关联会员标签成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * MemberTagsController.tagsRelUser:335）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code MemberTagsRelUserService.tagsRelUser}（:77-102）→ {@code MemberRelTagsBatchCreateService}
 * createRelTags / createRelTagsByUserId（替换）/ createRelTagsByTagId。
 * 副作用：INSERT/替换 members_rel_tags 关联。@Activated(routeAlias="member.tag.rel")。
 */
@Schema(name = "MemberRelTagSuccessEnvelope")
public class MemberRelTagSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public MemberRelTagDataDoc data;

	@Schema(name = "MemberRelTagData")
	public static class MemberRelTagDataDoc {

		@Schema(description = "操作是否成功（固定 true）", example = "true")
		public Boolean status;
	}
}