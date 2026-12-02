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
 * 仅 OpenAPI 文档；标签组列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * MemberTagsController.getTagGroupList:1120）。data 恒 2 键 total_count/list。
 * 证据：{@code MemberTagsListService.getTagGroupList}（:193-339）+ finishTagGroupList（:341-356）：
 * total_count=selectCount（int，封顶 Integer.MAX，**不含**虚拟系统组）；list=标签组行数组（每行 9 键，含 tags）；
 * with_system 且 page≤1 时前插虚拟「系统标签」组。group_name 非空（且非 "0"）时按组名或组内标签名匹配过滤。
 * 排序 created 降序；分页 page_size 缺省 20。副作用：只读查询 + 多语言切片。@Activated(routeAlias="member.taggroup.list")。
 */
@Schema(name = "MemberTagGroupListSuccessEnvelope")
public class MemberTagGroupListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表结果（恒 2 键）")
	public MemberTagGroupListDataDoc data;

	@Schema(name = "MemberTagGroupListData")
	public static class MemberTagGroupListDataDoc {

		@Schema(description = "总条数（selectCount，封顶 Integer.MAX_VALUE；不含虚拟系统组）", example = "10")
		public Integer total_count;

		@Schema(description = "标签组行数组（每行 9 键含 tags；created 降序；with_system 首页前插虚拟系统组；无数据 → []）")
		public List<MemberTagGroupListRowDoc> list;
	}
}