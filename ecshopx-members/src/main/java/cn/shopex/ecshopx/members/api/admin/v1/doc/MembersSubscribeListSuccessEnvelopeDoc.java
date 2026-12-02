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
 * 仅 OpenAPI 文档；订阅列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * MembersSubscribeController.getLists:47-72）。data 恒 2 键：total_count（int）/ list（行数组，见 MembersSubscribeListRow）。
 * 证据：{@code MembersSubscribeNoticeListService.getLists}（:67-175）——sub_type 缺省 goods；created DESC；
 * pageSize>0 → LIMIT/OFFSET，≤0 → 全部；total=0 → list=[]。
 * **time_start_begin 有效而 time_start_end 缺失/无效 → created<=NULL 恒空结果**。
 * 本方法无 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读）。
 * @Activated(routeAlias="member.subscribe.list")。
 */
@Schema(name = "MembersSubscribeListSuccessEnvelope")
public class MembersSubscribeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public MembersSubscribeListDataDoc data;

	/** data（恒 2 键）。证据：MembersSubscribeNoticeListService.getLists:119-174。 */
	@Schema(name = "MembersSubscribeListData")
	public static class MembersSubscribeListDataDoc {

		@Schema(description = "总数（int）", example = "100")
		public Integer total_count;

		@Schema(description = "订阅行数组（created DESC；每行见 MembersSubscribeListRow；无数据 []）")
		public List<MembersSubscribeListRowDoc> list;
	}
}