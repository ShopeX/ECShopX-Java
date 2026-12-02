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
 * 仅 OpenAPI 文档；会员标签列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * MemberTagsController.getTagsList:257-258）。data 恒 2 键 total_count/list。
 * 证据：{@code MemberTagsListService.getTagsList}（:182-185）：total_count=selectCount（int，封顶 Integer.MAX）；
 * list=标签行数组（每行 19 键，见 MemberTagListRow）；page_size>0 分页，否则（缺省 -1）返回全部。
 * 排序 created 降序；tag_name 模糊匹配 tag_name 或 tag_code；tag_status=self 仅私有，否则排除 self。
 * 副作用：只读查询 + 实时会员数统计 + 多语言切片。@Activated(routeAlias="member.tag.list")。
 */
@Schema(name = "MemberTagListSuccessEnvelope")
public class MemberTagListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果（恒 2 键）")
	public MemberTagListDataDoc data;

	@Schema(name = "MemberTagListData")
	public static class MemberTagListDataDoc {

		@Schema(description = "总条数（selectCount，封顶 Integer.MAX_VALUE）", example = "100")
		public Integer total_count;

		@Schema(description = "标签行数组（每行 19 键；created 降序；无数据 → []）")
		public List<MemberTagListRowDoc> list;
	}
}