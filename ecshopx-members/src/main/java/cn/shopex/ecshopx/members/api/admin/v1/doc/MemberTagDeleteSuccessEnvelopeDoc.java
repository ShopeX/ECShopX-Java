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
 * 仅 OpenAPI 文档；删除会员标签成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map{status:true})}，
 * MemberTagsController.deleteTag:356-365）。data 恒 1 键 status（布尔，固定 true）。
 * 证据：{@code MemberTagsCreateService.deleteTag}（:649-677）：tag_id trim 后按 tag_id+company_id 匹配，查无 → 直接返回（幂等成功）；
 * 命中行先全量过 {@code MemberSystemTagWriteGuard.rejectWrite}（任一 system → 422「系统标签不可编辑」）；
 * 行级分销商过滤（distributor_id 非 null 且 ≠ JWT distributor_id → 跳过；null distributor 行可删）。
 * 失败（均嵌入 422）：系统标签不可编辑 / DB 具体原因（mapDataAccess 缺省文案「创建失败」）。
 * 副作用（@Transactional）：DELETE members_tags + 6 语言切片表 outside_item_multi_lang_mod_lang_*（失败忽略）；
 * **不级联删除 members_rel_tags / members_tag_group_rel**。@Activated(routeAlias="member.tag.delete")。
 */
@Schema(name = "MemberTagDeleteSuccessEnvelope")
public class MemberTagDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public MemberTagDeleteDataDoc data;

	@Schema(name = "MemberTagDeleteData")
	public static class MemberTagDeleteDataDoc {

		@Schema(description = "删除状态（固定布尔 true；标签不存在亦幂等返回 true）", example = "true")
		public Boolean status;
	}
}