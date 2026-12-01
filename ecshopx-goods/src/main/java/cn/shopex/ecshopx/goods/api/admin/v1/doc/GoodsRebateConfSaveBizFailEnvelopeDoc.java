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
 * 仅 OpenAPI 文档；返利配置业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（方法级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：rebateConf 不能为空（null/空白串）；rebateConf 须为对象数组（List 元素非对象）；rebateConf 不是合法 JSON 数组（String 非法）；
 * rebateConf 格式错误（其他类型）；每项必须包含有效的 item_id（行 item_id 缺失/非数字）；rebateConf 行内容无法序列化为 JSON；
 * company_id 缺失或无效（JWT readRequiredLong）。本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsRebateConfSaveBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsRebateConfSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsRebateConfSaveBizFailDataDoc data;

	@Schema(name = "GoodsRebateConfSaveBizFailData")
	public static class GoodsRebateConfSaveBizFailDataDoc {

		@Schema(
				description =
						"错误文案：rebateConf 不能为空 / rebateConf 须为对象数组 / rebateConf 不是合法 JSON 数组 / rebateConf 格式错误 /"
								+ " 每项必须包含有效的 item_id / rebateConf 行内容无法序列化为 JSON / company_id 缺失或无效",
				example = "rebateConf 不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}