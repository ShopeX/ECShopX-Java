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
 * 仅 OpenAPI 文档；商品标签列表业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE）处理 BadRequestException/ResourceException：无嵌入码时 status_code=422，
 * 写出 {"data":{message,status_code}}（无真实 400/422）。
 * 文案：page 必填 / pageSize 必填（仅 camelCase 键，page_size 不接受）/ 分页参数错误（非整数或 page<1）/
 * 每页最多查询1000条数据（pageSize<1 或 >1000）/ company_id 缺失或无效（JWT readRequiredLong）/
 * distributor_id 无效（JWT 或 query 非数字）/ 前台显示类型错误（front_show 键存在但值非 0/1，ResourceException）。
 * 本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsTagsListBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsTagsListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsTagsListBizFailDataDoc data;

	@Schema(name = "GoodsTagsListBizFailData")
	public static class GoodsTagsListBizFailDataDoc {

		@Schema(
				description =
						"错误文案：page 必填 / pageSize 必填 / 分页参数错误 / 每页最多查询1000条数据 /"
								+ " company_id 缺失或无效 / distributor_id 无效 / 前台显示类型错误 / 商品ID参数错误",
				example = "page 必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}