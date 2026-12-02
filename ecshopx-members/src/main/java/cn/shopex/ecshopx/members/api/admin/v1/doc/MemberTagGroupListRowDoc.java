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
import java.util.List;

/**
 * 仅 OpenAPI 文档；标签组列表行（list 元素，恒 9 键）。
 * 证据：{@code MemberTagsCreateService.toSnakeGroupRow}（:734-750）8 键 +
 * {@code MemberTagsListService.getTagGroupList}（:317-331）追加 tags（组内标签行数组，每行 19 键，复用 MemberTagListRow）。
 * 虚拟「系统标签」组（{@code MemberTagGroupWithSystemHelper.buildVirtualSystemGroup}:45-57，with_system 且 page≤1 时前插）同形：
 * group_id="system"、group_name="系统标签"、description=""、distributor_id=0、wechat_group_id/created/updated=null、tags=系统标签行。
 * group_id 转字符串；company_id/distributor_id/created/updated ≤Integer.MAX 收窄 int32，否则 int64。类型来自 {@code MemberTagGroup} 域。
 */
@Schema(name = "MemberTagGroupListRow")
public class MemberTagGroupListRowDoc {

	@Schema(description = "标签组主键 ID（**字符串**；虚拟系统组固定 \"system\"；null → null）", example = "1")
	public String group_id;

	@Schema(description = "标签组名称（虚拟系统组固定「系统标签」）", example = "默认标签组")
	public String group_name;

	@Schema(description = "描述（nullable；虚拟系统组为空串）", example = "")
	public String description;

	@Schema(description = "公司 ID（≤Integer.MAX 时 int32，否则 int64）", example = "1")
	public Long company_id;

	@Schema(description = "分销商 ID（≤Integer.MAX 时 int32，否则 int64；虚拟系统组 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "企业微信标签组 ID（nullable；虚拟系统组 null）", example = "")
	public String wechat_group_id;

	@Schema(description = "创建时间（Unix 秒；≤Integer.MAX 时 int32；虚拟系统组 null）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒；≤Integer.MAX 时 int32；虚拟系统组 null）", example = "1700000000")
	public Long updated;

	@Schema(description = "组内标签行数组（每行 19 键，同会员标签列表行；按关联 created 降序；无标签 → []）")
	public List<MemberTagListRowDoc> tags;
}