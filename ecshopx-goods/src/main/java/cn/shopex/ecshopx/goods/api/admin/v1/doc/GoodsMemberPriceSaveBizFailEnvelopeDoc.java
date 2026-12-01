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
 * 仅 OpenAPI 文档；保存会员价业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（类级 @DingoResponse resource=DINGO/badRequest=DINGO_422
 * 的 GlobalExceptionHandler 分支同形态，但 Advice 优先；无真实 400/422）。
 * 文案：商品ID必填 / 会员价必填（requireNonBlankParam）；会员价数据有误（mprice 非法 JSON/非对象/空对象/值非对象/grade・vipGrade 缺失/元值非法/溢出）；
 * 商品不存在（mprice 键 SKU 本公司行缺失）；会员价必须大于0（元值≤0）；会员价格不能比销售价高（总部价守卫）；
 * 会员价格不能比门店销售价高（店铺号：{shopCode}）（门店非共享库存价守卫）；保存会员价失败（插入行数≠1）。
 * 注意：JWT company_id 缺失/非数字走真实 401 包装（AdminGoodsUploadRequestMerge.readRequiredLong 抛 UnauthorizedException），不走本形态。
 * 本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsMemberPriceSaveBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsMemberPriceSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsMemberPriceSaveBizFailDataDoc data;

	@Schema(name = "GoodsMemberPriceSaveBizFailData")
	public static class GoodsMemberPriceSaveBizFailDataDoc {

		@Schema(
				description =
						"错误文案：商品ID必填 / 会员价必填 / 会员价数据有误 / 商品不存在 / 会员价必须大于0 /"
								+ " 会员价格不能比销售价高 / 会员价格不能比门店销售价高（店铺号：{shopCode}） / 保存会员价失败",
				example = "会员价必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}