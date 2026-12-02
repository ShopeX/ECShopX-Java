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
 * 仅 OpenAPI 文档；会员列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * MembersController.getMemberList:253-266）。data 恒 3 键：list（行数组，见 MembersMemberListRow）/
 * total_count（COUNT DISTINCT user_id）/ datapass_block（x-datapass-block header/query/attr 原值，缺省 0）。
 * 证据：{@code AdminMemberGetMemberListService.getMemberList}（:181-299）——page 缺省 1、pageSize 缺省 20 上限 100；
 * user_id DESC；过滤无命中 → user_id IN(-1) 哨兵 → list=[]。
 * 失败（BadRequest 均嵌入 422）：分页参数错误 / 每页显示数量最大100 / 最多输入255字 / 最多输入50字 /
 * 请填写正确的开始日期 / 请填写正确的结束日期 / 有无购买记录参数不正确 / 请确认您选择的店铺是否存在 /
 * 请确认您选择的门店是否存在 / 付费会员类型参数不正确 / 来源推广员请填写正确的手机号 /
 * 请填写正确的生日开始日期 / 请填写正确的生日结束日期 / 参数 company_id 错误。
 * 副作用：只读查询 + 营销中心（getBindMembers/getBindSalespersonBatch）/CRM（getMemberList，crm 开启时）第三方只读调用 +
 * @DataPass 拦截器敏感数据放行审计。@Activated(routeAlias="member.list")。
 */
@Schema(name = "MembersMemberListSuccessEnvelope")
public class MembersMemberListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 3 键）")
	public MembersMemberListDataDoc data;

	/** data（恒 3 键）。证据：AdminMemberGetMemberListService.getMemberList:280-283。 */
	@Schema(name = "MembersMemberListData")
	public static class MembersMemberListDataDoc {

		@Schema(description = "会员行数组（user_id DESC；每行见 MembersMemberListRow；无命中 []）")
		public List<MembersMemberListRowDoc> list;

		@Schema(description = "总数（COUNT DISTINCT user_id，long）", example = "100")
		public Long total_count;

		@Schema(description = "datapass 阻断标记原值（x-datapass-block header/query/attr；缺省 0；非 0 时 mobile/username/inviter 脱敏）", example = "0")
		public Object datapass_block;
	}
}