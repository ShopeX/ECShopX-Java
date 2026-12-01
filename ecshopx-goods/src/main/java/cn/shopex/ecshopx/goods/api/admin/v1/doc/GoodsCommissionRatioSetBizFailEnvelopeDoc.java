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
 * 仅 OpenAPI 文档；佣金费率业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（方法级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：goods_id 无效（非数字）；commission_ratio 格式错误（非数字）；佣金比例必须大于0小于100（<0 或 >100，边界 0/100 允许）；
 * company_id 缺失或无效（JWT readRequiredLong）；未查询到更新数据（upsert 更新行数 0）。本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsCommissionRatioSetBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsCommissionRatioSetBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsCommissionRatioSetBizFailDataDoc data;

	@Schema(name = "GoodsCommissionRatioSetBizFailData")
	public static class GoodsCommissionRatioSetBizFailDataDoc {

		@Schema(
				description =
						"错误文案：goods_id 无效 / commission_ratio 格式错误 / 佣金比例必须大于0小于100 / company_id 缺失或无效 / 未查询到更新数据",
				example = "佣金比例必须大于0小于100")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}