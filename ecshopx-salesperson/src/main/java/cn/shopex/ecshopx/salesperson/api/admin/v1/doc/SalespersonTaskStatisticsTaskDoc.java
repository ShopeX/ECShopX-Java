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
 * 仅 OpenAPI 文档；data.task——任务详情 13 键（复用 toDetailFields；**任务查无 → 空数组 []**）。pics JSON 解析（非法 → 原样字符串）。
 */
@Schema(name = "SalespersonTaskStatisticsTask")
public class SalespersonTaskStatisticsTaskDoc {

	@Schema(description = "任务 ID", example = "6")
	public Long task_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "开始时间（Unix 秒）", example = "1765332000")
	public Long start_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765418400")
	public Long end_time;

	@Schema(description = "任务名", example = "双12推广任务")
	public String task_name;

	@Schema(description = "任务类型（1..4）", example = "1")
	public Integer task_type;

	@Schema(description = "任务指标", example = "10")
	public Integer task_quota;

	@Schema(description = "图片（JSON 解析；空白 → []；非法 → 原样字符串）", example = "[]")
	public Object pics;

	@Schema(description = "任务内容", example = "推广商品")
	public String task_content;

	@Schema(description = "是否全部门店", example = "false")
	public Boolean use_all_distributor;

	@Schema(description = "取消标记（DISABLED/ACTIVE，可 null）", example = "ACTIVE")
	public String disabled;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;
}
