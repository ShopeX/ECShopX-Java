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
 * 仅 OpenAPI 文档；下架会员任务业务失败 data（message + status_code 404/422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "PromotionsMemberTaskOffShelfBizFailData")
public class PromotionsMemberTaskOffShelfBizFailDataDoc {

	@Schema(description = "错误文案（本地化）：任务不存在（**404**，taskId+company 查无）/ 当前状态不可下架（**422**，draft/expired 或并发 UPDATE 0 行）",
			example = "当前状态不可下架")
	public String message;

	@Schema(description = "嵌入状态码：404（查无）或 422（不可下架）；HTTP 仍为 200", example = "422")
	public Integer status_code;
}