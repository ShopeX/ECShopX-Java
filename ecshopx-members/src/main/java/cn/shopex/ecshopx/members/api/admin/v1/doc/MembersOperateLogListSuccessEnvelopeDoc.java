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
 * 仅 OpenAPI 文档；会员操作日志成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * MembersController.gerMemberOperateLogList:2149-2179）。data 恒 2 键：total_count（int）/ list（行数组，见 MembersOperateLogListRow）。
 * 证据：{@code AdminMemberOperateLogListService.gerMemberOperateLogList}（:39-86）——
 * query user_id 非数字 → {total_count:0,list:[]}；0/空白 → 不过滤（全公司）；有效非 0 → 精确；
 * **固定 Page(1,100)**（无分页参数），created DESC；total_count=min(total,int max)。
 * 本方法无 BadRequest/Resource 路径（无 422 形态）；DB 异常未捕获 → 真实 500。副作用：无（只读）。
 * @Activated(routeAlias="member.operate.logs")。
 */
@Schema(name = "MembersOperateLogListSuccessEnvelope")
public class MembersOperateLogListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "日志数据（恒 2 键）")
	public MembersOperateLogListDataDoc data;

	/** data（恒 2 键）。证据：AdminMemberOperateLogListService.gerMemberOperateLogList:82-85。 */
	@Schema(name = "MembersOperateLogListData")
	public static class MembersOperateLogListDataDoc {

		@Schema(description = "总数（int，上限 int max；固定第 1 页 100 条）", example = "100")
		public Integer total_count;

		@Schema(description = "日志行数组（created DESC；每行 9 键；user_id 非数字/无数据 []）")
		public List<MembersOperateLogListRowDoc> list;
	}
}