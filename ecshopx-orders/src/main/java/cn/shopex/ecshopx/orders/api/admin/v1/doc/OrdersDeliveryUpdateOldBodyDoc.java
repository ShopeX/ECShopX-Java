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
import java.util.List;

/**
 * 仅 OpenAPI 文档；发货信息修改旧请求体（{@code @FlexibleBody(required=false) Map}，body 通道）。
 * 证据：OrderController.updateDeliveryOld:1306-1326 —— merged=form/query（FlexibleHttpServletParameterMap）先入，
 * **body 覆盖**；order_id（path trim）/company_id/operator_type=admin/operator_id 由控制器强制注入，用户键不可覆盖。
 * AdminOrderUpdateDeliveryOldService.updateDeliveryOld:80-291 读取 4 键：
 * delivery_type（resolveDeliveryType:364-374：null/空白/"0" → batch；必须 batch/sep，否则 422「订单发货类型必选」）；
 * batch 分支 delivery_corp/delivery_code 必填（trim 空白 → 422「快递公司必填」/「快递单号必填」）；
 * sep 分支 sepInfo 必填（null/空白 → 422「拆单信息必填」；parseSepInfoRoot:308-326 接受 JSON 数组字符串或数组，
 * 非数组/元素非对象/item_id 不可解析 → 422「拆单信息格式错误」；元素 delivery_corp/delivery_code 任一空白 → 跳过该元素；
 * 子订单查无 → 422「订单号为{orderId},商品id为{item_id}的子订单不存在」），顶层 delivery_corp/delivery_code 可选
 * （mergedStringOrNull:353-362：缺失 → null、null → ""、否则 trim，写入订单/关联行）。
 * 订单须 WAIT_BUYER_CONFIRM 且 normal 实体族，否则 422。company_id/operator_id 由 JWT 注入。
 */
@Schema(
		name = "OrdersDeliveryUpdateOldBody",
		description = "发货信息修改旧请求体（batch 分支 delivery_corp/delivery_code 必填；sep 分支 sepInfo 必填；body 覆盖同名 form/query）")
public class OrdersDeliveryUpdateOldBodyDoc {

	@Schema(
			description = "发货类型（可选；null/空白/\"0\" → batch；必须 batch（整单）/sep（拆单），其余值 → 422「订单发货类型必选」）",
			example = "batch")
	public Object delivery_type;

	@Schema(
			description = "快递公司编码（**batch 分支必填**，trim 空白 → 422「快递公司必填」；sep 分支可选顶层值：缺失 → null、null → \"\"、"
					+ "否则 trim，写入订单/关联行；sep 元素内同名键逐子订单生效）",
			example = "SF")
	public Object delivery_corp;

	@Schema(
			description = "快递单号（**batch 分支必填**，trim 空白 → 422「快递单号必填」；sep 分支可选顶层值，语义同 delivery_corp）",
			example = "SF1234567890")
	public Object delivery_code;

	@Schema(
			description = "拆单信息（**sep 分支必填**；JSON 数组或 JSON 数组字符串；null/空白 → 422「拆单信息必填」；"
					+ "非数组/元素非对象/item_id 不可解析 → 422「拆单信息格式错误」；元素 delivery_corp/delivery_code 任一空白 → 跳过该元素不更新）")
	public List<OrdersDeliveryUpdateOldSepInfoItemDoc> sepInfo;

	/** sepInfo 元素 3 键。证据：updateDeliveryOld:163-198（item_id/delivery_corp/delivery_code）。 */
	@Schema(name = "OrdersDeliveryUpdateOldSepInfoItem")
	public static class OrdersDeliveryUpdateOldSepInfoItemDoc {

		@Schema(
				requiredMode = Schema.RequiredMode.REQUIRED,
				description = "子订单商品行 ID（**必填**；数字或数字字符串，parseLineItemId:328-344；不可解析 → 422「拆单信息格式错误」；"
						+ "公司+订单范围查无 → 422「订单号为{orderId},商品id为{item_id}的子订单不存在」）",
				example = "1001")
		public Object item_id;

		@Schema(description = "该子订单快递公司编码（trim；与 delivery_code 任一空白 → 跳过该元素）", example = "SF")
		public Object delivery_corp;

		@Schema(description = "该子订单快递单号（trim；与 delivery_corp 任一空白 → 跳过该元素）", example = "SF1234567890")
		public Object delivery_code;
	}
}
