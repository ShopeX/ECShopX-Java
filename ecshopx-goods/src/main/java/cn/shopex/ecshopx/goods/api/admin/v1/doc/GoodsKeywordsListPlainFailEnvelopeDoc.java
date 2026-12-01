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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取关键词真实 HTTP 400 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：query 参数绑定失败（page/pageSize 原生 long、distributor_id Long 非数字）→ MethodArgumentTypeMismatchException，
 * GoodsAdminV1ExceptionAdvice 不处理该异常，{@code GlobalExceptionHandler.handleTypeMismatch} →
 * 真实 400 ApiResult.fail(400, "参数类型错误: " + 参数名)。
 * 注意：JWT company_id 缺失/非数字为包装 200（见 GoodsKeywordsListBizFailEnvelope）；
 * 过滤器/拦截器 401 为 Dingo 信封，方法内 UnauthorizedException 为包装 401（unauthorized=true，见 CompanysAuthFailWrappedEnvelope）。
 */
@Schema(
		name = "GoodsKeywordsListPlainFailEnvelope",
		description = "真实 HTTP 400 标准 ApiResult（无 data；query 参数类型错误）")
public class GoodsKeywordsListPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案：参数类型错误: page / 参数类型错误: pageSize / 参数类型错误: distributor_id", example = "参数类型错误: page")
	public String msg;
}