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
 * 仅 OpenAPI 文档；删除标签组成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status",Boolean.TRUE))}，
 * MemberTagsController.deleteTagGroup:1233-1235）。data 恒 1 键 status（布尔，固定 true）。
 * 证据：{@code MemberTagsCreateService.deleteTagGroup}（:679-728）：组查无 → 直接返回（幂等成功）；
 * 组内标签已绑定会员（members_rel_tags count>0）→ 422「该标签组下的标签已绑定会员，无法删除」；
 * 否则 {@code MemberTagGroupDeleteTxService.deleteTagGroupInTransaction}（@Transactional）删除组关联/会员关联/孤儿标签/组。
 * path group_id 经 parseLongOrZero（非数字 → 0 → 组查无 → 幂等成功）。副作用：DELETE 多表。@Activated(routeAlias="member.taggroup.delete")。
 */
@Schema(name = "MemberTagGroupDeleteSuccessEnvelope")
public class MemberTagGroupDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public MemberTagGroupDeleteDataDoc data;

	@Schema(name = "MemberTagGroupDeleteData")
	public static class MemberTagGroupDeleteDataDoc {

		@Schema(description = "删除状态（固定布尔 true；组不存在亦幂等返回 true）", example = "true")
		public Boolean status;
	}
}