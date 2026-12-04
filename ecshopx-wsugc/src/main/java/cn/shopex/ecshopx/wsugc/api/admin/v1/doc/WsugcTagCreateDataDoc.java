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
 * 仅 OpenAPI 文档；新建图片标签成功 data（tag 行 16 字段 + message，恒 17 键，键按字母序）。
 */
@Schema(name = "WsugcTagCreateData")
public class WsugcTagCreateDataDoc {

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

	@Schema(description = "人工拒绝原因（新建 null）")
	public Object manual_refuse_reason;

	@Schema(description = "人工审核时间（新建 null）")
	public Object manual_verify_time;

	@Schema(description = "结果文案，固定 创建成功", example = "创建成功")
	public Object message;

	@Schema(description = "操作人手机号（JWT；缺省字符串0）", example = "0")
	public Object mobile;

	@Schema(description = "操作人 id", example = "1001")
	public Object operator_id;

	@Schema(description = "排序（恒 0）", example = "0")
	public Object p_order;

	@Schema(description = "来源（恒 2）", example = "2")
	public Object source;

	@Schema(description = "状态（DB 默认值）", example = "1")
	public Object status;

	@Schema(description = "标签 id", example = "1")
	public Object tag_id;

	@Schema(description = "标签名", example = "秋季新品")
	public Object tag_name;

	@Schema(description = "更新时间秒", example = "1767225600")
	public Object updated;

	@Schema(description = "用户 id（恒 0）", example = "0")
	public Object user_id;
}
