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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购企微关联行（work_wechat_rel，恒 13 键）。
 * work_userid 取 salesperson_info.work_userid（无 → 空串）；is_friend/is_bind Boolean → 1/0；user_info/salesperson_info 无匹配 → []（空数组非空对象）。
 */
@Schema(name = "WorkWechatRelListRow")
public class WorkWechatRelListRowDoc {

	@Schema(description = "关联行 id", example = "1")
	public Long id;

	@Schema(description = "公司 id（行值）", example = "1")
	public Long company_id;

	@Schema(description = "企微成员 userid（取 salesperson_info；无 → 空串）", example = "WangWu")
	public String work_userid;

	@Schema(description = "导购 id", example = "12")
	public Long salesperson_id;

	@Schema(description = "外部联系人 userid（null → 空串）", example = "wmAbCdEfGh")
	public String external_userid;

	@Schema(description = "微信 unionid（null → 空串）", example = "oUnion123")
	public String unionid;

	@Schema(description = "会员 id", example = "1001")
	public Long user_id;

	@Schema(description = "是否好友（Boolean → 1/0）", example = "1")
	public Integer is_friend;

	@Schema(description = "是否绑定（Boolean → 1/0）", example = "0")
	public Integer is_bind;

	@Schema(description = "绑定时间秒", example = "0")
	public Long bound_time;

	@Schema(description = "加好友时间秒", example = "1767225600")
	public Long add_friend_time;

	@Schema(description = "会员信息（45 键行或 []，见 WorkWechatRelListUserInfo）")
	public Object user_info;

	@Schema(description = "导购信息（24 键行或 []，见 WorkWechatRelListSalespersonInfo）")
	public Object salesperson_info;
}
