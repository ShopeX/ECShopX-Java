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
 * 仅 OpenAPI 文档；H5 自配送发货业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（WxappOrderDeliveryService / WxappFrontMerchantSelfDeliveryAccessGuard / AdminNormalOrderDeliveryCoreService）：
 * 订单号缺少！（order_id 键缺失/null/空白）；此订单不存在！（assoc/normal_orders 查无、非 Long order_id 按 0、发货后回读缺失）；
 * 当前订单类型不支持发货（effective=supplier_order）；缺少类型/缺少快递公司/缺少物流单号/缺少拆单发货信息；
 * 自配送订单发货必须选择配送状态/自配送订单发货必须选择配送员（merchant 单）；
 * 订单未支付，不能发货（NOTPAY）；订单已取消，不能发货（CANCEL）；订单有退款待处理，不能发货（WAIT_PROCESS/REFUND_PROCESS）；
 * 订单已发货，不能重复发货（delivery_status=DONE）；拆单信息不正确（sepInfo null/空白/解析失败/空数组）；
 * 缺少订单id（核心 company_id/order_id/sepInfo.id 缺失或非数字）；
 * 订单号为{N}的订单不存在/订单号为{N}的订单,发货商品数量格式错误：{row}/订单号为{N}的订单,发货商品数量错误:{numStr}/
 * 订单号为{N}的订单,发货商品不正确/订单号为{N}的订单,发货商品已发货/订单号为{N}的订单,发货商品数量{num}大于购买数量{remain}；
 * 供应商商品请由供应商发货（本接口 supplier_id 恒 0，商品行含供应商即拒绝）；订单商品明细不存在/没有可发货的商品（upload_remaining=1）；
 * 创建发货单失败/订单关联信息不存在。
 * **嵌入 403**：无权操作该单据（门禁失败走 ForbiddenException，见 Forbidden403 信封）。
 */
@Schema(
		name = "OrdersFrontOrderDeliveryBizFailEnvelope",
		description = "自配送发货业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontOrderDeliveryBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOrderDeliveryBizFailDataDoc data;

	@Schema(name = "OrdersFrontOrderDeliveryBizFailData")
	public static class OrdersFrontOrderDeliveryBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "订单已发货，不能重复发货")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}