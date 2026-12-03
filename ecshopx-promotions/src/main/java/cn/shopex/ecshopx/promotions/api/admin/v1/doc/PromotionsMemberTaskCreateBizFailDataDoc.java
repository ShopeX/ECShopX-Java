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
 * 仅 OpenAPI 文档；新建会员任务业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsMemberTaskCreateBizFailData")
public class PromotionsMemberTaskCreateBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化）：请填写任务名称 / 任务名称不能超过100字 / 请填写任务开始和结束时间 / 结束时间必须晚于开始时间（begin≥end）/"
							+ " 结束时间必须晚于当前时间（end≤now）/ 任务类型无效（category+detail 非已知对）/ 任务频次配置无效 /"
							+ " 请配置可见人群标签（audience_mode 非法 / visible・hidden 标签空 / combine 非法）/ 请填写任务规则说明 /"
							+ " 请至少配置一种奖励（reward_config 非对象/无有效 points・coupon_id）/ 任务规则配置无效（类型专属校验失败）",
			example = "请至少配置一种奖励")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}