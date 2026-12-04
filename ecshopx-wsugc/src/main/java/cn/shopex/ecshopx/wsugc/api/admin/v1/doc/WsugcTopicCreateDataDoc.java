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
 * 仅 OpenAPI 文档；新建话题成功 data（topic 行 17 字段 + message，恒 18 键，键按字母序）。
 */
@Schema(name = "WsugcTopicCreateData")
public class WsugcTopicCreateDataDoc {

	@Schema(description = "AI 拒绝原因（新建 null）")
	public Object ai_refuse_reason;

	@Schema(description = "AI 审核时间（新建 null）")
	public Object ai_verify_time;

	@Schema(description = "公司 id（JWT）", example = "1")
	public Object company_id;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Object created;

	@Schema(description = "是否启用（DB 默认值）", example = "1")
	public Object enabled;

	@Schema(description = "是否置顶（恒重置 0）", example = "0")
	public Object is_top;

	@Schema(description = "人工拒绝原因（新建 null）")
	public Object manual_refuse_reason;

	@Schema(description = "人工审核时间（新建 null）")
	public Object manual_verify_time;

	@Schema(description = "结果文案：创建话题成功 / 更新话题成功", example = "创建话题成功")
	public Object message;

	@Schema(description = "手机号（本端点不设置；新建 null）")
	public Object mobile;

	@Schema(description = "操作人 id（JWT）", example = "1001")
	public Object operator_id;

	@Schema(description = "排序（恒重置 0）", example = "0")
	public Object p_order;

	@Schema(description = "来源（恒重置 2）", example = "2")
	public Object source;

	@Schema(description = "状态（DB 默认值）", example = "1")
	public Object status;

	@Schema(description = "话题 id", example = "1")
	public Object topic_id;

	@Schema(description = "话题名", example = "秋季穿搭")
	public Object topic_name;

	@Schema(description = "更新时间秒", example = "1767225600")
	public Object updated;

	@Schema(description = "用户 id（恒重置 0）", example = "0")
	public Object user_id;
}
