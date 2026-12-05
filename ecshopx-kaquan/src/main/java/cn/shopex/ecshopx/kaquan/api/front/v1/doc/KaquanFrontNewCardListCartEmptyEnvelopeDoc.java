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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 结算选券购物车为空包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code UserDiscountValidItemsResolver.resolve}——is_checkout 非 false/0 且 items 未传时加载购物车
 * （cart_type=cxd 且 cxdid>0 → 导购购物车；否则普通购物车），结果为空 → ResourceException「购物车为空」。
 */
@Schema(
		name = "KaquanFrontNewCardListCartEmptyEnvelope",
		description = "购物车为空包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontNewCardListCartEmptyEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontNewCardListCartEmptyDataDoc data;

	@Schema(name = "KaquanFrontNewCardListCartEmptyData")
	public static class KaquanFrontNewCardListCartEmptyDataDoc {

		@Schema(description = "错误文案，固定：购物车为空", example = "购物车为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}