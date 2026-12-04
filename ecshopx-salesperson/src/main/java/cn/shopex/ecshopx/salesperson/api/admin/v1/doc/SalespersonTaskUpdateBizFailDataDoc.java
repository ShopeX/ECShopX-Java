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
 * 仅 OpenAPI 文档；修改导购任务业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SalespersonTaskUpdateBizFailData")
public class SalespersonTaskUpdateBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：无效的任务ID（path 非数字）/ 任务开始时间必填・任务结束时间必填（缺失/非法时间）/ 任务名称必填 /"
			+ " 任务完成指标至少1次 / 任务类型必填（缺失/非法/不在 1..4）/ 任务开始时间不能大于结束时间 / 此时间段存在该类型任务（重叠 guard 排除自身）/"
			+ " 未查询到更新数据（selectById 查无/UPDATE 0 行）/ 任务开始之后不允许编辑（start<now<end）/ {异常 message 透传}（关联重建异常）",
			example = "任务开始之后不允许编辑")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
