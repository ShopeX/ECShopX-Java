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
 * 仅 OpenAPI 文档；新增标签组成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * MemberTagsController.createTagGroup:1094）。data 为新建标签组行（8 键，**不含 tags**，复用 MemberTagGroupRow）。
 * 证据：{@code MemberTagsCreateService.createTagGroup}（:262-271）selectById 回读 persisted，返回 toSnakeGroupRow。
 * 失败（均嵌入 422）：标签组名称不能为空 / 创建失败 / 标签名称不能为空 / 标签名称不能重复 / 系统标签不可编辑（DB 具体原因）。
 * 副作用（@Transactional）：INSERT members_tag_groups（首个组时自动建「默认标签组」）+ INSERT members_tag_group_rel（绑定 tag_ids）
 * + 可选 INSERT members_tags（tags 项）+ 多语言切片写入。@Activated(routeAlias="member.taggroup.add")。
 */
@Schema(name = "MemberTagGroupCreateSuccessEnvelope")
public class MemberTagGroupCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建标签组行（8 键，不含 tags）")
	public MemberTagGroupRowDoc data;
}