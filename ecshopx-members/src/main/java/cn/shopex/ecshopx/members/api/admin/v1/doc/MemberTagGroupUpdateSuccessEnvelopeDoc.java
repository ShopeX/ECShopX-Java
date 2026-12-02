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
 * 仅 OpenAPI 文档；编辑标签组成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * MemberTagsController.updateTagGroup:1534）。data 恒 2 键：group_id（**JSON number**，long 回显 path 解析值）+
 * group_name（trim 后入参），**不回读组行、不含 tags**。
 * 证据：{@code MemberTagsCreateService.updateTagGroup}（:437-440）out.put("group_id", groupId) + out.put("group_name", groupName)。
 * 失败（均嵌入 422）：标签组名称不能为空 / 标签组ID不能为空 / 标签组不存在 / 标签名称不能为空 / 标签名称不能重复 /
 * 标签不存在或不属于当前公司 / 系统标签不可编辑 / 创建失败 / 标签组不存在或不属于当前公司（或 DB 具体原因）。
 * 副作用（@Transactional）：UPDATE members_tag_groups + deleteids 级联删除 + tags upsert（INSERT/UPDATE members_tags、
 * 多语言切片、幂等 INSERT members_tag_group_rel）。@Activated(routeAlias="member.taggroup.update")。
 */
@Schema(name = "MemberTagGroupUpdateSuccessEnvelope")
public class MemberTagGroupUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "编辑结果（恒 2 键：group_id 数字回显 + group_name）")
	public MemberTagGroupUpdateResultDoc data;

	/** 成功 data（2 键）。证据：MemberTagsCreateService.updateTagGroup:437-440。 */
	@Schema(name = "MemberTagGroupUpdateResult")
	public static class MemberTagGroupUpdateResultDoc {

		@Schema(description = "标签组 ID（path 解析后的 long 回显，JSON number）", example = "1")
		public Long group_id;

		@Schema(description = "编辑后的标签组名称（trim 后入参回显）", example = "高价值人群组")
		public String group_name;
	}
}