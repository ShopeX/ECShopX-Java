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
 * 仅 OpenAPI 文档；确认取消审核请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code OrderController.confirmOrderCancel}（:1016-1037）：merged = query/form 参数先入，
 * JSON body 后入（**同名键 body 覆盖 query/form**），再覆写 order_id 为 path 值。
 * 服务读取键（AdminOrderConfirmCancelService.confirmOrderCancel:69-123）：
 * check_cancel（必填，normalizeCheckCancel:177-195 Boolean/true/false → 1/0，trim 后须 0/1；
 * 空 → 422「是否同意必填」；其他 → 422「是否同意取值无效」）；
 * shop_reject_reason（check_cancel=0 时必填，trim 空白 → 422「拒绝退款时原因必填」）；
 * order_type（null/trim 空 → normal；normal_pointsmall 积分商城分支；supplier_order/membercard/白名单外 → 422「无此类型订单！」）；
 * refund_bn（可选，AftersalesRefundService.parseRefundBnOrNull:726-738 trim 空/"0"/≤0 → 视为未指定；
 * 指定按单号定位，未指定取最新 READY 售前退款单）。
 * company_id/operator_type/operator_id 由 JWT 注入；supplier 会话以 operator_id 为 supplier_id 审核本供应商售前取消退款（与平台同规则）。
 */
@Schema(
		name = "OrdersConfirmCancelBody",
		description = "确认取消审核请求体（check_cancel 必填；可改经 query/form 传递，JSON body 同名键覆盖 query/form）")
public class OrdersConfirmCancelBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "是否同意取消（必填；1/0，布尔 true/false 与字符串 \"true\"/\"false\"（忽略大小写）归一为 1/0；"
					+ "trim 后空 → 422「是否同意必填」；非 0/1 → 422「是否同意取值无效」。1 同意退款 / 0 拒绝退款）",
			example = "1")
	public Object check_cancel;

	@Schema(
			description = "商家拒绝理由（check_cancel=0 时必填，trim 空白 → 422「拒绝退款时原因必填」；同意时忽略，拒审写入取消单 shop_reject_reason）",
			example = "商品已出库，无法退款")
	public Object shop_reject_reason;

	@Schema(
			description = "订单类型（可选；null/trim 空 → normal。normal_pointsmall 走积分商城分支（逐笔审核返回最后一笔）；"
					+ "supplier_order/membercard → 422「无此类型订单！」；其余按 15 类抽象白名单小写判定：service/bargain/normal_bargain/normal/"
					+ "service_groups/groups/normal_groups/normal_seckill/service_seckill/normal_drug/normal_shopguide/normal_excard/"
					+ "normal_community/normal_shopadmin/normal_employee_purchase，白名单外 → 422「无此类型订单！」）",
			example = "normal")
	public Object order_type;

	@Schema(
			description = "退款单号（可选；trim 空/\"0\"/非数字/≤0 视为未指定。指定时按 refund_bn 精确定位（不限状态，非 READY 审核时报对应状态文案）；"
					+ "未指定时抽象分支取最新 refund_type=1 且 aftersales_bn IS NULL 的 READY 售前退款单（supplier 会话加 supplier_id 过滤），"
					+ "积分商城分支取同条件 7 状态（READY/AUDIT_SUCCESS/SUCCESS/CANCEL/REFUNDCLOSE/PROCESSING/CHANGE）列表逐笔处理）",
			example = "2202311141234567890")
	public Object refund_bn;
}