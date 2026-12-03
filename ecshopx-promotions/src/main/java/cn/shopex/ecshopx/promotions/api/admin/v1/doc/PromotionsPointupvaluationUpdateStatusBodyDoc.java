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
 * 仅 OpenAPI 文档；积分升值状态（结束活动）请求体（PUT /pointupvaluation/updatestatus，@FlexibleBody(required=false) Map；
 * query 同名键等价合并，body 覆盖 query）。证据 PointupvaluationActivityCreateService.updateStatus。
 * 仅读取 activity_id：**null/空白 → WHERE activity_id IS NULL（自增主键恒查无 → 422）**；非数字 → 422「未查询到更新数据」；
 * 数字（含 ≤0）按值精确匹配。**无状态校验，可重复结束**。
 */
@Schema(name = "PromotionsPointupvaluationUpdateStatusBody")
public class PromotionsPointupvaluationUpdateStatusBodyDoc {

	@Schema(description = "活动 ID（**实际必填**：null/空白 → IS NULL 恒查无 422「未查询到更新数据」；非数字 → 同文案；id+company 查无/UPDATE 0 行同文案）",
			example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object activity_id;
}