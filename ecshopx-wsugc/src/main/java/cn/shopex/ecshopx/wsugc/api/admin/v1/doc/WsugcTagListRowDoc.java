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
 * 仅 OpenAPI 文档；标签列表行（键 ksort；toAdminListRowMap：formatDetail(stripMobile=false)）。
 * 基础 16 键 + created_text/updated_text（同值）+ status_text + userInfo 条件键（user_id 非 0，admin 白名单 6 键）+ **mobile 恒保留（与详情不同）** + rank 条件键（tag_name 搜索时）。
 * manual_verify_time null→0、>0 → 时间文本；ai_verify_time null→null、0→字符串0、其他→数值。
 */
@Schema(name = "WsugcTagListRow")
public class WsugcTagListRowDoc {

	@Schema(description = "标签 id", example = "1")
	public Object tag_id;

	@Schema(description = "标签名", example = "秋季新品")
	public Object tag_name;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Object created;

	@Schema(description = "创建时间文本（created>0）", example = "2026-01-01 00:00:00")
	public Object created_text;

	@Schema(description = "更新时间文本（**与 created_text 同值**，代码原样）", example = "2026-01-01 00:00:00")
	public Object updated_text;

	@Schema(description = "排序", example = "0")
	public Object p_order;

	@Schema(description = "用户 id（null→0）", example = "0")
	public Object user_id;

	@Schema(description = "公司 id", example = "1")
	public Object company_id;

	@Schema(description = "是否启用", example = "1")
	public Object enabled;

	@Schema(description = "状态", example = "1")
	public Object status;

	@Schema(description = "状态文案（0 待审核/1 审核通过/2 机器拒绝/3 待人工审核/4 人工拒绝；其他空串）", example = "审核通过")
	public Object status_text;

	@Schema(description = "操作人 id", example = "1001")
	public Object operator_id;

	@Schema(description = "来源", example = "2")
	public Object source;

	@Schema(description = "更新时间秒", example = "1767225600")
	public Object updated;

	@Schema(description = "AI 审核时间（null→null；0→字符串0；其他→数值）", nullable = true)
	public Object ai_verify_time;

	@Schema(description = "人工审核时间（null→0；>0 → yyyy-MM-dd HH:mm:ss 文本）", example = "0")
	public Object manual_verify_time;

	@Schema(description = "人工拒绝原因", nullable = true)
	public Object manual_refuse_reason;

	@Schema(description = "AI 拒绝原因", nullable = true)
	public Object ai_refuse_reason;

	@Schema(description = "操作人手机号（**列表形态恒保留**，详情才移除）", example = "13800138000")
	public Object mobile;

	@Schema(description = "用户信息（条件键：user_id 非 0；admin 白名单 6 键存在者，键排序）", example = "{\"nickname\":\"用户A\",\"user_id\":1001}")
	public java.util.Map<String, Object> userInfo;

	@Schema(description = "排序权重（**条件键：tag_name 搜索时才有**；名称全等 → -1 否则 tag_id；行按 rank,tag_id 升序）", example = "-1")
	public Long rank;
}
