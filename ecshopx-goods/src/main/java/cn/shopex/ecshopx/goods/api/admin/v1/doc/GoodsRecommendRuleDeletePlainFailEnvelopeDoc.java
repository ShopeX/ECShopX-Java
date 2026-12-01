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
 * 仅 OpenAPI 文档；删除商品推荐规则真实 HTTP 400 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：路径 id 为原生 long，非数字 → 绑定失败 MethodArgumentTypeMismatchException，
 * 控制器局部 Advice 均不处理，{@code GlobalExceptionHandler.handleTypeMismatch} →
 * 真实 400 ApiResult.fail(400, "参数类型错误: id")。
 */
@Schema(
		name = "GoodsRecommendRuleDeletePlainFailEnvelope",
		description = "真实 HTTP 400 标准 ApiResult（无 data；路径 id 类型错误）")
public class GoodsRecommendRuleDeletePlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案，固定 参数类型错误: id", example = "参数类型错误: id")
	public String msg;
}