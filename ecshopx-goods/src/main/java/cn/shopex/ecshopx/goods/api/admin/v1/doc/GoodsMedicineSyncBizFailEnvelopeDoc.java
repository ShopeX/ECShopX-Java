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
 * 仅 OpenAPI 文档；同步药品业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（方法级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：请选择要同步的商品（goods_id 缺省/空）；goods_id 格式错误（非数字/非法类型）；company_id 缺失或无效（JWT readRequiredLong）；
 * 商品不存在（goods_id 无匹配行）；商品【{item_name}】非药品（is_medicine≠1）；商品【{item_name}】药品数据缺失（无 normal 药品行）；
 * 商品【{item_name}】药品审核已通过（audit_status=2）。item_name 经多语言覆盖（Accept-Language/country_code）。本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsMedicineSyncBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsMedicineSyncBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsMedicineSyncBizFailDataDoc data;

	@Schema(name = "GoodsMedicineSyncBizFailData")
	public static class GoodsMedicineSyncBizFailDataDoc {

		@Schema(
				description =
						"错误文案：请选择要同步的商品 / goods_id 格式错误 / company_id 缺失或无效 / 商品不存在 /"
								+ " 商品【{item_name}】非药品 / 商品【{item_name}】药品数据缺失 / 商品【{item_name}】药品审核已通过",
				example = "请选择要同步的商品")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}