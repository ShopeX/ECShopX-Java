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
 * 仅 OpenAPI 文档；新增会员标签成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * MemberTagsController.createTags:131）。data 为新建标签行（19 键，复用 MemberTagListRow）。
 * 证据：{@code MemberTagsCreateService.createTags}（:152）返回 {@code MemberTagsSnakeFormatter.toSnakeTagRow(row)}；
 * 新建行 tag_kind=manual（type=manual）、tag_status 缺省 online、source 缺省 self、saleman_id/self_tag_count/category_id 缺省 0、
 * rule_version 缺省 1、tag_icon/wechat_tag_id/code 为 null。
 * 失败（均嵌入 422）：标签名称不能为空 / 标签名称不能重复 / 系统标签不可编辑 / 创建失败 / 标签组不存在或不属于当前公司。
 * 副作用（@Transactional）：INSERT members_tags + 多语言切片写入 + 可选 INSERT members_tag_group_rel（group_id 绑定）。
 * @Activated(routeAlias="member.tag.add")。
 */
@Schema(name = "MemberTagCreateSuccessEnvelope")
public class MemberTagCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建标签行（19 键，同会员标签列表行）")
	public MemberTagListRowDoc data;
}