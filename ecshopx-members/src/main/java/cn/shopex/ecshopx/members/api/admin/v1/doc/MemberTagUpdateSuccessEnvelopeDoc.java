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
 * 仅 OpenAPI 文档；更新会员标签成功信封（**标准 ApiResult**，{@code ApiResult.ok(row)}，
 * MemberTagsController.updateTags:363）。data 为更新后标签行（19 键，复用 MemberTagListRow）。
 * 证据：{@code MemberTagsUpdateService.updateTags}（:122-126）UPDATE 后 selectById 回读 refreshed，
 * 返回 {@code MemberTagsSnakeFormatter.toSnakeTagRow(refreshed)}。
 * 失败（均嵌入 422）：tagId不能为空 / tagId格式错误 / 标签名称不能为空 / 标签颜色 / 标签字体颜色 /
 * 未查询到更新数据 / 系统标签不可编辑 / 更新失败（DB 具体原因）。
 * 副作用（@Transactional）：UPDATE members_tags（tag_name/tag_color/font_color/description/category_id/updated）。
 * @Activated(routeAlias="member.tag.update")。
 */
@Schema(name = "MemberTagUpdateSuccessEnvelope")
public class MemberTagUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后标签行（19 键，同会员标签列表行）")
	public MemberTagListRowDoc data;
}