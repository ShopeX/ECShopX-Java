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
 * 仅 OpenAPI 文档；导购企微关联日志行（work_wechat_rel_logs，恒 10 键 + 条件键 log_type）。
 * **remarks 含冒号时拆分：首段 → log_type、次段 → remarks（仅取第 2 段，其余丢弃，代码原样）**；无冒号 → remarks 原样且无 log_type 键。
 * salesperson_info 复用关联列表 24 键行（WorkWechatRelListSalespersonInfo）；无匹配 → []。
 */
@Schema(name = "WorkWechatRelLogsRow")
public class WorkWechatRelLogsRowDoc {

	@Schema(description = "日志行 id", example = "1")
	public Long id;

	@Schema(description = "公司 id（行值）", example = "1")
	public Long company_id;

	@Schema(description = "企微成员 userid（行值；null → 空串）", example = "WangWu")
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

	@Schema(description = "记录时间秒", example = "1767225600")
	public Long created;

	@Schema(description = "备注（原 remarks 含冒号时为第 2 段；无冒号原样，可 null）", example = "导购员外部联系人添加好友关系")
	public String remarks;

	@Schema(description = "日志类型（**条件键**：原 remarks 含冒号时的首段；无冒号不出现）", example = "add_friend")
	public String log_type;

	@Schema(description = "导购信息（24 键行或 []，见 WorkWechatRelListSalespersonInfo）")
	public Object salesperson_info;
}
