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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺分类业务 ResourceException 平铺信封（**真实 HTTP 422**）。
 * 本控制器**类级无 @DingoResponse** → {@code GlobalExceptionHandler.handleResourceException} 解析 ann==null →
 * {@code ResponseEntity.status(422).body(ApiResult.fail(422, msg))}，NON_NULL data 省略。
 * 新增分类时 {@code DistributorCategoryService.create} 捕获 DataIntegrityViolationException →
 * ResourceException「数据保存失败」。区别于 HTTP 200 嵌入 422 校验信封（{@code CompanysBizFailEnvelope}）。
 */
@Schema(name = "DistributionCategoryResourceFailPlainEnvelope")
public class DistributionCategoryResourceFailPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 422", example = "422")
	public Integer code;

	@Schema(description = "错误文案（如「数据保存失败」）", example = "数据保存失败")
	public String msg;
}