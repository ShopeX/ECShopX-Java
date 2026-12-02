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
 * 仅 OpenAPI 文档；微信用户列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * WechatFansController.getWxFansList:88-113）。data 恒 2 键：total_count（int）/ list（行数组，见 WechatFansListRow，19 键）。
 * 证据：{@code WechatFansListService.getWxFansList}（:55-133）——
 * tag_id 非 0 数字 → 标签分支（绑定 open_id 集合 + **强制 subscribed=true**）；tag_id 非数字 → {total_count:0,list:[]}；
 * 否则 subscribed 过滤（0/false → false，其余含缺省 → true）+ nickname/remark 模糊；created DESC；
 * company_id/authorizer_appid 取 JWT（可 null）。count 超 int → ArithmeticException → 真实 500。
 * 本方法无 BadRequest/Resource 路径（无 422 形态）。副作用：无（只读）。
 * @Activated(routeAlias="wxFans.list")。
 */
@Schema(name = "WechatFansListSuccessEnvelope")
public class WechatFansListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public WechatFansListDataDoc data;

	/** data（恒 2 键）。证据：WechatFansListService.getWxFansList:129-132。 */
	@Schema(name = "WechatFansListData")
	public static class WechatFansListDataDoc {

		@Schema(description = "总数（int）", example = "100")
		public Integer total_count;

		@Schema(description = "粉丝行数组（created DESC；每行 19 键；无数据 []）")
		public List<WechatFansListRowDoc> list;
	}
}