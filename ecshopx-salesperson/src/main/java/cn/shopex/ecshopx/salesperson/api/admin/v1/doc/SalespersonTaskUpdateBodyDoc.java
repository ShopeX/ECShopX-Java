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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改导购任务请求体（@FlexibleBody(required=false) Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。时间为 Unix 秒整数（BigDecimal 整数校验，无毫秒/日期字符串支持）。
 * **任务进行中（start<now<end）不可编辑**；同类型时段重叠 guard 排除自身。
 */
@Schema(name = "SalespersonTaskUpdateBody")
public class SalespersonTaskUpdateBodyDoc {

	@Schema(description = "开始时间（**必填 Unix 秒整数**；缺失/空白/小数/非法 → 422「任务开始时间必填」；>end → 422「任务开始时间不能大于结束时间」）",
			example = "1765332000", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object start_time;

	@Schema(description = "结束时间（**必填 Unix 秒整数**；校验同 start，文案「任务结束时间必填」）",
			example = "1765418400", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object end_time;

	@Schema(description = "任务名称（**必填非空**（trim）；否则 422「任务名称必填」）", example = "双12推广任务", requiredMode = Schema.RequiredMode.REQUIRED)
	public String task_name;

	@Schema(description = "任务完成指标（**必填整数 ≥1**；缺失/小数/＜1 → 422「任务完成指标至少1次」）",
			example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object task_quota;

	@Schema(description = "任务类型（**必填 1 分享/2 拉新/3 用户下单/4 用户福利**；其他/非法 → 422「任务类型必填」）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"1", "2", "3", "4"})
	public Object task_type;

	@Schema(description = "是否全部门店（宽松 bool：Boolean/非 0 数字/非 0 字符串 → true；**小数/非数字字符串也 true**；null/0/空 → false；true 时忽略 distributor_id 并清空关联）",
			example = "false")
	public Object use_all_distributor;

	@Schema(description = "关联店铺 ID 数组（可选；数组/集合/标量宽松解析，非法元素忽略；参与重叠 guard；use_all=false 时全删重建关联（仅命中店铺））",
			example = "[5,6]")
	public Object distributor_id;

	@Schema(description = "图片（可选；null → []；字符串原样落库（空串 → []）；数组/对象序列化 JSON）", example = "[]")
	public Object pics;

	@Schema(description = "任务内容（可选；String.valueOf 原样，可 null）", example = "推广商品")
	public Object task_content;
}
