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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 取消订单请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：WxappOrderController.cancelOrder → WxappOrderCancelService.cancelOrder ——
 * 读取 order_id/cancel_reason/other_reason 三键；company_id/user_id/mobile/chief_id 取自 JWT claims。
 * order_id **必填**（空白 → 嵌入 400 订单号必填；非 Long → 400 订单号格式错误）。
 * **身份 gate**：本人（assoc.user_id 宽松等值 claims.user_id，cancel_from=buyer）或团长
 * （claims.chief_id>0 且=community_order_rel_activity.chief_id，cancel_from=chief），否则 422 订单数据异常。
 * other_reason 非空时**覆盖** cancel_reason；已支付（非 NOTPAY）整单取消两者皆空 → 422 取消原因必选，。
 * 路由：assoc.delivery_status=PENDING → 整单取消（AdminNormalOrderFullCancelService）；否则部分发货取消（PartialCancel）。
 */
@Schema(name = "OrdersFrontOrderCancelBody", description = "取消订单入参（query/body 等价合并，body 优先；order_id 必填）")
public class OrdersFrontOrderCancelBodyDoc {

	@Schema(description = "订单号（**必填**；空白 → 嵌入 400 订单号必填；非 Long → 400 订单号格式错误；assoc 查无 → 422 订单号为N的订单不存在）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "202612070001")
	public Object order_id;

	@Schema(description = "取消原因（预设文案；已支付整单取消时与 other_reason 皆空 → 422 取消原因必选，）", example = "不想要了")
	public String cancel_reason;

	@Schema(description = "其他原因（非空时**覆盖** cancel_reason 作为最终原因文本）", example = "")
	public String other_reason;
}