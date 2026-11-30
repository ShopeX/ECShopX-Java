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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；交易单详情 refund_list 元素
 * （{@code BspayTradeRefundSnippetQueryService.listRefundSnippets} 4 键，源 aftersales_refund）。
 */
@Schema(name = "BsPayTradeInfoRefundRow", description = "退款摘要行（4 键）")
public class BsPayTradeInfoRefundRowDoc {

	@Schema(description = "退款单号", example = "202311270000001")
	public Long refund_bn;

	@Schema(description = "订单 id", nullable = true, example = "1001")
	public Long order_id;

	@Schema(description = "实退金额（分；null → 0）", example = "100")
	public Integer refunded_fee;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer created;
}