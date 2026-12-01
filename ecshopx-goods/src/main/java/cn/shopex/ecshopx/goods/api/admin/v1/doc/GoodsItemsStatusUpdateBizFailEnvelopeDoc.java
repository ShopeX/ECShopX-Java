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
 * 仅 OpenAPI 文档；批量状态业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（方法级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：items 格式错误（items JSON 串非法）；未指定商品（items/query 均缺省）；商品id必填（items 非对象数组/goods_id 缺省/空白/非数字）；
 * 状态必填（status 空白）；参数类型错误（query 非对象/串）；company_id 缺失或无效 / operator_id 缺失或无效（JWT readRequiredLong）；
 * 供应商商品不可售（onsale 且供应商关联商品不可售）；处方药商品需要开启医药行业配置才能上架（非 instock 且存在处方药未开启医药配置）；
 * 处方药商品【{item_name}】审核通过后才能上架（非 instock 且处方药待审核 audit_status 1/3）。本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsItemsStatusUpdateBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsItemsStatusUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsItemsStatusUpdateBizFailDataDoc data;

	@Schema(name = "GoodsItemsStatusUpdateBizFailData")
	public static class GoodsItemsStatusUpdateBizFailDataDoc {

		@Schema(
				description =
						"错误文案：items 格式错误 / 未指定商品 / 商品id必填 / 状态必填 / 参数类型错误 / company_id 缺失或无效 /"
								+ " operator_id 缺失或无效 / 供应商商品不可售 / 处方药商品需要开启医药行业配置才能上架 / 处方药商品【{item_name}】审核通过后才能上架",
				example = "未指定商品")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}