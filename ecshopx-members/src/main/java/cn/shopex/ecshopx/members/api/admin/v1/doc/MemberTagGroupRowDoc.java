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
 * 仅 OpenAPI 文档；标签组行（**8 键，不含 tags**）。
 * 证据：{@code MemberTagsCreateService.toSnakeGroupRow}（:734-750）逐键写入：
 * group_id（转字符串）/group_name/description/company_id/distributor_id/wechat_group_id/created/updated。
 * 用于新增/编辑标签组成功响应 data（{@code createTagGroup}:271 / {@code updateTagGroup} 返回 toSnakeGroupRow）。
 * 区别于列表行 MemberTagGroupListRow（额外含 tags）：本行**无 tags 键**。
 * company_id/distributor_id/created/updated ≤Integer.MAX 收窄 int32，否则 int64。类型来自 {@code MemberTagGroup} 域。
 */
@Schema(name = "MemberTagGroupRow")
public class MemberTagGroupRowDoc {

	@Schema(description = "标签组主键 ID（**字符串**；null → null）", example = "1")
	public String group_id;

	@Schema(description = "标签组名称", example = "默认标签组")
	public String group_name;

	@Schema(description = "描述（nullable）", example = "")
	public String description;

	@Schema(description = "公司 ID（≤Integer.MAX 时 int32，否则 int64）", example = "1")
	public Long company_id;

	@Schema(description = "分销商 ID（≤Integer.MAX 时 int32，否则 int64）", example = "0")
	public Long distributor_id;

	@Schema(description = "企业微信标签组 ID（nullable）", example = "")
	public String wechat_group_id;

	@Schema(description = "创建时间（Unix 秒；≤Integer.MAX 时 int32，否则 int64）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒；≤Integer.MAX 时 int32，否则 int64）", example = "1700000000")
	public Long updated;
}