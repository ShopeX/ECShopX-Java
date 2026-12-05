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
 * 仅 OpenAPI 文档；企业 id 缺失失败（**真实 HTTP 422 标准 ApiResult**，ResourceException(公司ID不能为空) → 类级 resource=PLAIN → ApiResult.fail(422,msg)）。证据：DistributorController.getDistributorCategoryList + GlobalExceptionHandler.handleResourceByAnnotation PLAIN 分支。
 */
@Schema(name = "DistributionCategoryCompany422Envelope")
public class DistributionCategoryCompany422EnvelopeDoc {

	@Schema(description = "业务码，固定 422", example = "422")
	public Integer code;

	@Schema(description = "固定文案", example = "公司ID不能为空")
	public String msg;
}
