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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑会员任务业务/参数失败 data（message + status_code 422 或 **404（查无）**，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "PromotionsMemberTaskUpdateBizFailData")
public class PromotionsMemberTaskUpdateBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化）：任务不存在（**status_code=404**，taskId+company 查无）/ 仅待发布状态可编辑（非 draft）/"
							+ " 任务类型不可修改（type_category/type_detail 与 DB 不一致）/ 请填写任务名称 / 任务名称不能超过100字 /"
							+ " 请填写任务开始和结束时间 / 结束时间必须晚于开始时间 / 结束时间必须晚于当前时间 / 任务频次配置无效 /"
							+ " 请配置可见人群标签 / 请填写任务规则说明 / 请至少配置一种奖励 / 任务规则配置无效（其余 status_code=422）",
			example = "仅待发布状态可编辑")
	public String message;

	@Schema(description = "嵌入状态码：422（校验失败）或 404（查无）；HTTP 仍为 200", example = "422")
	public Integer status_code;
}