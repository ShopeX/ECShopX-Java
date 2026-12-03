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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；订单改价（预览）成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderController.markDown:3494）。data = 改价预览订单信息树（155 键上限，见 OrdersMarkdownData）。
 * **纯预览无持久化**：AdminOrderMarkDownService.markDown → previewOnly（SELECT assoc/orders/items/trade/cancel/
 * rel_dada/rel_ziti/delivery + 商品目录/规格/企业购），不调 persistAfterMarkdown；落库走 /order/markdown/confirm。
 * @Activated(routeAlias="order.markdown")；@DataPass 注解存在但本方法无遮罩应用代码。
 */
@Schema(name = "OrdersMarkdownSuccessEnvelope")
public class OrdersMarkdownSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "改价预览订单信息（155 键上限，见 OrdersMarkdownData）")
	public OrdersMarkdownDataDoc data;
}