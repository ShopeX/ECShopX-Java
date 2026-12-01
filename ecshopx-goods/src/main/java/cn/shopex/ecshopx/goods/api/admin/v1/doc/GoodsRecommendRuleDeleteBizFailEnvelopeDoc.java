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
 * 仅 OpenAPI 文档；删除商品推荐规则业务失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsRecommendRuleAdminService.requireRule} 规则不存在/他公司 → ResourceException（多语言文案，
 * goods.recommend.rule_not_found：zh-CN「规则不存在」/ en-US「Rule not found」等，LocaleContextHolder 语种）；
 * 控制器局部 @ExceptionHandler 仅处理 BadRequestException/冲突异常，ResourceException 经
 * {@code GoodsAdminV1ExceptionAdvice}（HIGHEST_PRECEDENCE）写出 {"data":{message,status_code:422}}（无真实 422）。
 * 本条上述异常不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsRecommendRuleDeleteBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsRecommendRuleDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsRecommendRuleDeleteBizFailDataDoc data;

	@Schema(name = "GoodsRecommendRuleDeleteBizFailData")
	public static class GoodsRecommendRuleDeleteBizFailDataDoc {

		@Schema(description = "错误文案（多语言）：规则不存在 / Rule not found 等（规则不存在/他公司）", example = "规则不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}