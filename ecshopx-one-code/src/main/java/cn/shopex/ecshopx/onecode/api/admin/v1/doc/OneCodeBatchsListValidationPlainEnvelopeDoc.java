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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取物品批次列表分页校验失败信封（**真实 HTTP 422 标准 ApiResult**）：
 * 方法级 @DingoResponse **resource=PLAIN** → {@code GlobalExceptionHandler.handleResourceByAnnotation} PLAIN 分支
 * {@code ApiResult.fail(422, msg)}（NON_NULL，data 省略；fieldErrors 不展开）。
 * 来源：assertBatchsListPagination——page/pageSize 缺失/空白/非整数/<1，或 pageSize>100 →
 * ResourceException「获取批次列表出错.」（逐字段 errors 收集后仅抛统一文案）。
 */
@Schema(name = "OneCodeBatchsListValidationPlainEnvelope")
public class OneCodeBatchsListValidationPlainEnvelopeDoc {

	@Schema(description = "业务码，固定 422", example = "422")
	public Integer code;

	@Schema(description = "统一校验文案", example = "获取批次列表出错.")
	public String msg;
}