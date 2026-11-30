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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；申请查看敏感数据请求体（{@code @FlexibleBody Map}，required=true，仅 body 无 query 合并）。
 * 证据：{@code OperatorsController.applyDataPass}（start_time/end_time yyyy-MM-dd 必填、date_type 0/1、
 * range 正则+归一化、reason 可选；admin 类型禁止申请）→ {@code OperatorDataPassApplyService.apply}
 * （周末边界校验、同人重叠检测、INSERT status=0）。
 */
@Schema(
		name = "CompanysDataPassApplyBody",
		description =
				"敏感数据申请请求体（5 键；start_time/end_time/date_type 必填；company_id/operator_id 由 JWT 注入；"
						+ "admin 类型账号报「账号错误」不可申请）")
public class CompanysDataPassApplyBodyDoc {

	@Schema(
			description = "生效开始日期（必填 yyyy-MM-dd，系统时区当日 0 点转 Unix 秒；缺失/空白/格式非法/超 int 报「请输入日期」HTTP 200+422）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "2023-11-15")
	public String start_time;

	@Schema(
			description = "生效结束日期（必填 yyyy-MM-dd，同 start_time 规则；date_type=1 时起始为周六且跨度≤1 天、"
					+ "或周日且跨度≤0 报「日期存在错误」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "2023-11-22")
	public String end_time;

	@Schema(
			description = "日期类型（必填：0 每天 / 1 每周一到周五；toString+trim parseInt，缺失/空串/非数字/超出 0..1 报「日期类型必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"0", "1"},
			example = "1")
	public Object date_type;

	@Schema(
			description = "时间段（可选；缺失/null=全天；出现即须匹配 H:MM-H:MM（时 1-2 位、分 2 位）否则「时间范围错误」；"
					+ "段内时 0..24、分 0..59 否则「时间范围格式错误」；归一化时补零两位、**分钟原样**（如 8:5-18:30 → 08:5-18:30））",
			example = "8:00-18:00")
	public String range;

	@Schema(description = "申请理由（可选；toString 原样，null 归空串）", example = "客服需要联系会员")
	public String reason;
}