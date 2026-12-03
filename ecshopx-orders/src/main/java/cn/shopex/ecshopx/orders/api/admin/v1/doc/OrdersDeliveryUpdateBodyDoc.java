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
 * 仅 OpenAPI 文档；发货信息修改请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：OrderController.updateDelivery merged=query+body（body 覆盖）+ requireDeliveryCorpAndCodeForUpdate
 * （delivery_corp/delivery_code 两分支均必填）+ AdminOrderUpdateDeliveryService.updateDelivery:72-242。
 * 读取 6 用户键：delivery_corp/delivery_code（必填）、self_delivery_status（merchant 分支必填，
 * 枚举 PACKAGED/DELIVERING/DONE/CONFIRMING，大小写敏感）、self_delivery_operator_id（merchant 可选，
 * null/空白 → 0，非数字 → 422「配送员标识无效」）、delivery_remark/delivery_pics（可选，仅 merchant 流程日志）。
 * orders_delivery_id 由 path 注入；company_id/operator_type=admin/operator_id 由 JWT 注入，非入参。
 * 全部校验失败抛无嵌入码 BadRequest/ResourceException → OrdersAdminV1ExceptionAdvice → HTTP 200 嵌入 422。
 */
@Schema(
		name = "OrdersDeliveryUpdateBody",
		description = "发货信息修改请求体（delivery_corp/delivery_code 必填；merchant 自配分支加 self_delivery_status）")
public class OrdersDeliveryUpdateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "快递公司编码（**必填，两分支均校验**；null/空白 → 422「物流公司编码必填」；"
					+ "courier 分支按 kuaidi100 开关查 company_rel_logistics 得 corp_name，查无 → 「其他」）",
			example = "SF")
	public Object delivery_corp;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "物流单号（**必填，两分支均校验**；null/空白 → 422「物流公司快递号必填」；courier 分支写入发货单）",
			example = "SF1234567890")
	public Object delivery_code;

	@Schema(
			description = "自配送状态（订单 receipt_type=merchant 时**必填**；缺失/空白 → 422「自配送状态必填」；"
					+ "枚举 PACKAGED 已打包 / DELIVERING 配送中 / DONE 商品已送达 / CONFIRMING 取消配送，"
					+ "**大小写敏感**，其余 → 422「自配送状态无效」；CONFIRMING 清零配送员与费用；DONE 写送达时间）",
			example = "DONE")
	public Object self_delivery_status;

	@Schema(
			description = "自配送员 ID（merchant 分支可选；null/空白 → 0；字符串非数字/其他类型 → 422「配送员标识无效」；"
					+ "订单费用为 0 且本值 >0 时按配送员结算方式计费：查无员工 → 422「选择的配送员不存在，请确认」；"
					+ "结算方式非 order/amount → 422「配送员结算方式无效」；amount 方式 total_fee 非数字 → 422「订单不存在」）",
			example = "1")
	public Object self_delivery_operator_id;

	@Schema(description = "配送备注（可选；仅 merchant 分支写入流程日志 delivery_remark）", example = "已打包")
	public Object delivery_remark;

	@Schema(description = "配送图片（可选；仅 merchant 分支写入流程日志 pics）", example = "[\"https://example.com/delivery/1.jpg\"]")
	public Object delivery_pics;
}