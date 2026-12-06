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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 会员注销成功信封（标准 ApiResult，front MembersController.deleteMember）。
 * 证据：{@code WxappMemberDeleteMemberService.deleteMember}——data 恒 2 键 status/msg，**三分支**：
 * ①不可注销（会员查无/存在未完成普通订单）→ {status:false,msg:member_logout_config.title 或默认「订单完成之前，无法注销会员。如有疑问，请联系客服」}；
 * ②可注销但 is_delete 未确认 → {status:true,msg:**脱敏手机号**}（预检确认，不删除）；
 * ③is_delete 确认 → 注销事务后 {status:true,msg:注销成功}。
 * 注销事务（@Transactional）：开放平台/数云解绑（第三方）→ DELETE wechat_users（按 unionid）/members_associations/members_address/members_info/members
 * + 新客标签回收 + 禁用分销员 + 删除付费会员关联 + INSERT members_delete_record（手机号固定加密）；内部异常统一转 422 注销失败。
 */
@Schema(name = "MembersFrontMemberDeleteSuccessEnvelope")
public class MembersFrontMemberDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "注销结果（2 键三分支）")
	public MembersFrontMemberDeleteDataDoc data;

	@Schema(name = "MembersFrontMemberDeleteData")
	public static class MembersFrontMemberDeleteDataDoc {

		@Schema(description = "false=被阻止（未完成订单/会员查无）；true=预检通过或注销成功（以 msg 区分）", example = "true")
		public Boolean status;

		@Schema(description = "三分支文案：阻止=协议 title 或默认阻止文案；预检=脱敏手机号（如 138****0000）；成功=注销成功",
				example = "注销成功")
		public String msg;
	}
}