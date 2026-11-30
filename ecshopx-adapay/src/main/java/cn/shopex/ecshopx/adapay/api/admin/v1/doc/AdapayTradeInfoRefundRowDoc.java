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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；交易单退款片段行，对应
 * {@code AdapayTradeRefundSnippetQueryService.listRefundSnippets}（4 键）。
 */
@Schema(name = "AdapayTradeInfoRefundRow", description = "退款片段行（4 键）")
public class AdapayTradeInfoRefundRowDoc {

	@Schema(description = "退款单号（bigint）", example = "20231127001")
	public Long refund_bn;

	@Schema(description = "订单 id（bigint）", example = "1001")
	public Long order_id;

	@Schema(description = "已退金额（分；null → 0）", example = "100")
	public Integer refunded_fee;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;
}