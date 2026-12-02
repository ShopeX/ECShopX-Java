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
 * 仅 OpenAPI 文档；添加商品标签业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE）处理 BadRequestException/ResourceException：无嵌入码时 status_code=422，
 * 写出 {"data":{message,status_code}}（无真实 400/422）。
 * 文案：company_id 缺失或无效（JWT readRequiredLong，BadRequest）；distributor_id 无效（JWT 非数字，BadRequest）；
 * 标签名称不能为空 / 标签颜色 / 标签字体颜色 / 前台显示类型错误（validateCreateTagParams，Resource）；
 * 标签名称不能重复（同公司+同店铺同名，Resource）；创建标签失败（insert 后 tag_id null，Resource）。
 * 本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsTagsCreateBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsTagsCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsTagsCreateBizFailDataDoc data;

	@Schema(name = "GoodsTagsCreateBizFailData")
	public static class GoodsTagsCreateBizFailDataDoc {

		@Schema(
				description =
						"错误文案：company_id 缺失或无效 / distributor_id 无效 / 标签名称不能为空 / 标签颜色 /"
								+ " 标签字体颜色 / 前台显示类型错误 / 标签名称不能重复 / 创建标签失败",
				example = "标签名称不能重复")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}