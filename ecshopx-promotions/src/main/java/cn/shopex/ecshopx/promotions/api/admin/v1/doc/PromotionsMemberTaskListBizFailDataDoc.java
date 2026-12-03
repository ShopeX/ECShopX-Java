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
 * 仅 OpenAPI 文档；会员任务列表参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsMemberTaskListBizFailData")
public class PromotionsMemberTaskListBizFailDataDoc {

	@Schema(description = "错误文案（本地化）：请同时选择开始和结束时间（filter_begin/filter_end 只传其一）/ 结束时间必须晚于开始时间（begin>end，**相等允许**）/ 任务状态无效（display_status 非 4 枚举）",
			example = "请同时选择开始和结束时间")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}