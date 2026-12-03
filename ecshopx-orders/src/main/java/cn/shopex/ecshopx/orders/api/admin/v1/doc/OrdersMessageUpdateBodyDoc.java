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
 * 仅 OpenAPI 文档；更新消息（标记已读）请求体（OrderMessageController.updateMsg:123-165，merged=query/form+body，body 覆盖）。
 * msg_type/distributor_id **必填**（缺失 → 422「消息类型必填」/「店铺编号必填」；严格解析失败 → 422「消息类型参数类型错误」/「店铺编号类型错误」）。
 * order_id/after_sales_bn/is_all_read **至少一个有效值**（isEmptyForMessageGate：null/空白/\"0\"/0/false/空集合无效；
 * 全无效 → 422「缺少参数」）。order_id/after_sales_bn 有效时构造 content LIKE 片段
 * "\"orderId\":\"{值}\"" / "\"afterSalesBn\":\"{值}\""（\\ % _ 转义；**两者同时有效时 after_sales_bn 覆盖 order_id**）；
 * 仅 is_all_read 有效 → 无 LIKE，整批标记。无值域校验（不校验订单存在性）。
 */
@Schema(name = "OrdersMessageUpdateBody")
public class OrdersMessageUpdateBodyDoc {

	@Schema(description = "消息类型（**必填**；1 售后订单 / 2 待发货订单 / 3 未妥投订单；严格 parseInt，非数字 → 422「消息类型参数类型错误」）", example = "2")
	public Object msg_type;

	@Schema(description = "店铺 ID（**必填**；严格 parseLong，非数字 → 422「店铺编号类型错误」；0=平台自营）", example = "0")
	public Object distributor_id;

	@Schema(
			description = "订单号（与 after_sales_bn/is_all_read 至少一个有效；有效 → content LIKE \"%\\\"orderId\\\":\\\"{值}\\\"%\" 定向标记；空白/\"0\"/0/false 视为无效）",
			example = "202311010001")
	public Object order_id;

	@Schema(
			description = "售后单号（与 order_id/is_all_read 至少一个有效；有效 → content LIKE afterSalesBn 片段定向标记；**与 order_id 同时有效时本键覆盖**）",
			example = "20231101000101")
	public Object after_sales_bn;

	@Schema(
			description = "全部标记已读（与 order_id/after_sales_bn 至少一个有效；有效值（非 null/空白/\"0\"/0/false）且无 order_id/after_sales_bn 片段 → 该类型全部未读整批标记）",
			example = "1")
	public Object is_all_read;
}