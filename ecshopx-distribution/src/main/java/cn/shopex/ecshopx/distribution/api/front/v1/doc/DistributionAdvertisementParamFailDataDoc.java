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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；distributor_id 参数失败 data（HTTP 200 嵌入 422，**DistributionFrontV1BadRequestFieldErrorsAdvice 展开 errors**，DINGO_422，无 code 键）。message 恒「参数错误.」；errors.distributor_id = [validation.required]（缺失/空白）或 [validation.integer]（非 Long）。
 */
@Schema(name = "DistributionAdvertisementParamFailData")
public class DistributionAdvertisementParamFailDataDoc {

	@Schema(description = "固定文案", example = "参数错误.")
	public String message;

	@Schema(description = "字段错误（distributor_id → validation.required / validation.integer 单元素数组）", example = "{\"distributor_id\":[\"validation.required\"]}")
	public java.util.Map<String, java.util.List<String>> errors;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;
}
