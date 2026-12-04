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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新建角标成功 data（恒 19 键：badge 行 18 字段 + message）。
 */
@Schema(name = "WsugcBadgeCreateData")
public class WsugcBadgeCreateDataDoc {

	@Schema(description = "角标 id", example = "1")
	public Long badge_id;

	@Schema(description = "角标名称", example = "新品")
	public String badge_name;

	@Schema(description = "角标备注（可 null）", example = "新品上架角标")
	public String badge_memo;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Integer created;

	@Schema(description = "排序（恒重置 0）", example = "0")
	public Integer p_order;

	@Schema(description = "是否置顶（恒重置 0）", example = "0")
	public Integer is_top;

	@Schema(description = "用户 id（恒 0）", example = "0")
	public Integer user_id;

	@Schema(description = "公司 id（JWT）", example = "1")
	public Long company_id;

	@Schema(description = "是否启用（新建 1；更新保留）", example = "1")
	public Integer enabled;

	@Schema(description = "状态（恒重置 1）", example = "1")
	public Integer status;

	@Schema(description = "操作人 id（JWT）", example = "1001")
	public Long operator_id;

	@Schema(description = "来源（恒重置 2）", example = "2")
	public Integer source;

	@Schema(description = "更新时间秒", example = "1767225600")
	public Integer updated;

	@Schema(description = "AI 审核时间（新建 null）")
	public Object ai_verify_time;

	@Schema(description = "人工审核时间（新建 null）")
	public Object manual_verify_time;

	@Schema(description = "人工拒绝原因（新建 null）")
	public Object manual_refuse_reason;

	@Schema(description = "AI 拒绝原因（新建 null）")
	public Object ai_refuse_reason;

	@Schema(description = "操作人手机号（JWT；缺省空串）", example = "")
	public String mobile;

	@Schema(description = "结果文案：创建角标成功 / 更新角标成功", example = "创建角标成功")
	public String message;
}
