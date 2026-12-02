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
 * 仅 OpenAPI 文档；更新商品标签业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE）处理 BadRequestException/ResourceException：无嵌入码时 status_code=422，
 * 写出 {"data":{message,status_code}}（无真实 400/422）。
 * 文案：company_id 缺失或无效（JWT readRequiredLong，BadRequest）；distributor_id 无效（JWT 非数字，BadRequest）；
 * tagId不能为空（tag_id null/非数字，控制器校验先于服务）；标签名称不能为空 / 标签颜色 / 标签字体颜色 / 前台显示类型错误（validateUpdateTagParams）；
 * 标签不存在（selectById null）；未查询到更新数据（他公司/update 影响 0 行）；没有权限编辑该标签（JWT distributor_id≠0 且行店铺不一致）；
 * 标签名称不能重复（同公司+同行店铺同名排除自身）。
 * 本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsTagsUpdateBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsTagsUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsTagsUpdateBizFailDataDoc data;

	@Schema(name = "GoodsTagsUpdateBizFailData")
	public static class GoodsTagsUpdateBizFailDataDoc {

		@Schema(
				description =
						"错误文案：company_id 缺失或无效 / distributor_id 无效 / tagId不能为空 / 标签名称不能为空 /"
								+ " 标签颜色 / 标签字体颜色 / 前台显示类型错误 / 标签不存在 / 未查询到更新数据 /"
								+ " 没有权限编辑该标签 / 标签名称不能重复",
				example = "没有权限编辑该标签")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}