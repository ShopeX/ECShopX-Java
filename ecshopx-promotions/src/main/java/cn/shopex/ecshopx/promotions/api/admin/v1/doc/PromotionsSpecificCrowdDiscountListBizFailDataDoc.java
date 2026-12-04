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
 * 仅 OpenAPI 文档；定向促销列表参数失败 data（message + status_code 422，无 code 键；全部硬编码文案）。
 */
@Schema(name = "PromotionsSpecificCrowdDiscountListBizFailData")
public class PromotionsSpecificCrowdDiscountListBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：页码格式不正确（page 非整数）/ 每页条数格式不正确（pageSize 非整数）/"
			+ " 定向人群ID格式不正确（specific_id truthy 但非整数）/ 状态参数格式不正确（status truthy 但非整数）",
			example = "页码格式不正确")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
