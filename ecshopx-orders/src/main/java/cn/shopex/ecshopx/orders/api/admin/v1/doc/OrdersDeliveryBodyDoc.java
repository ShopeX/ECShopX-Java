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
 * 仅 OpenAPI 文档；订单发货请求体（{@code @FlexibleBody(required=false) Map}，**CT 依赖**：
 * application/json → JSON body；其他 CT → form/query 参数 map，FlexibleBodyMethodArgumentResolver.readBody:113-134；
 * 控制器不再额外合并 query）。证据：OrderController.delivery:613-636 + deliveryOrderIdFromBody:638-647 +
 * AdminOrderDeliveryService.delivery:69-131 + AdminNormalOrderDeliveryCoreService.deliveryNormalPhysical:142-347。
 * 读取 10 用户键：order_id（必填，数字字符串 >0）、delivery_type（必填 batch/sep，大小写不敏感；其余值无校验 → NPE → 500）、
 * delivery_corp（必填）、delivery_code（必填；merchant 自配空白 → Redis 自动生成 yyyyMMdd#_n）、
 * sepInfo（sep 必填，JSON 数组字符串 [{id,delivery_num}]，delivery_num ^[1-9][0-9]*$）、
 * self_delivery_status/self_delivery_operator_id（merchant 必填）、delivery_remark/delivery_pics/upload_remaining（可选）。
 * supplier 会话非 sep 自动转 sep（AdminSupplierDeliveryParamsAdjustService:51-104）。
 * company_id/operator_type/operator_id/supplier_id 由 JWT 注入；user_id/logi_name/ship_mobile 内部派生，非入参。
 * 全部校验失败抛无嵌入码 Resource/BadRequestException → OrdersAdminV1ExceptionAdvice → HTTP 200 嵌入 422。
 */
@Schema(
		name = "OrdersDeliveryBody",
		description = "订单发货请求体（order_id/delivery_type/delivery_corp/delivery_code 必填；sep 加 sepInfo；merchant 自配加 self_delivery_status/self_delivery_operator_id）")
public class OrdersDeliveryBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（**必填**；字符串化 trim 非空且非 \"0\"，须为 >0 数字字符串；"
					+ "缺失/空白/\"0\"/非数字/≤0 → 422「订单号缺少！」）",
			example = "202311010001")
	public Object order_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发货类型（**必填**；缺失/空白 → 422「缺少类型」；batch 整单 / sep 拆单，大小写不敏感；"
					+ "supplier 会话非 sep 自动转 sep；其余非空值无枚举校验，拆单分支空指针 → 500）",
			example = "batch")
	public Object delivery_type;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "快递公司编码（**必填**；缺失/空白 → 422「缺少快递公司」；用于 logistics 表查 logi_name 与发货单 corp_name）",
			example = "SF")
	public Object delivery_corp;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "物流单号（**必填**；缺失/空白 → 422「缺少物流单号」；"
					+ "**例外**：receipt_type=merchant 自配且空白 → Redis DeliveryNo 自增自动生成 yyyyMMdd#_n）",
			example = "SF1234567890")
	public Object delivery_code;

	@Schema(
			description = "拆单发货信息（delivery_type=sep 时**必填**，缺失 → 422「缺少拆单发货信息」；"
					+ "JSON 数组字符串，元素读 id（订单商品行 ID，缺失/非数字 → 422「缺少订单id」）与"
					+ " delivery_num（正整数 ^[1-9][0-9]*$；缺失/空白 → 422「发货商品数量格式错误」；非法 → 422「发货商品数量错误」；"
					+ "大于剩余可发数量 → 422「发货商品数量{num}大于购买数量{remain}」）；"
					+ "null/空白/解析失败/空数组 → 422「拆单信息不正确」；行不存在/供应商不匹配 → 422「发货商品不正确」；"
					+ "行已发货 → 422「发货商品已发货」；平台/店铺会话含供应商行 → 422「供应商商品请由供应商发货」）",
			example = "[{\"id\":1,\"delivery_num\":2}]")
	public Object sepInfo;

	@Schema(
			description = "自配送状态（receipt_type=merchant 时**必填**；空白 → 422「自配送订单发货必须选择配送状态」；"
					+ "整单发货完成时写入订单 self_delivery_status；枚举 CONFIRMING/RECEIVEORDER/PACKAGED/DELIVERING/DONE/NOTMERCHANT）",
			example = "DONE")
	public Object self_delivery_status;

	@Schema(
			description = "自配送员 ID（receipt_type=merchant 时**必填** >0；缺失/非法/≤0 → 422「自配送订单发货必须选择配送员」；"
					+ "写入发货单与订单 self_delivery_operator_id）",
			example = "1")
	public Object self_delivery_operator_id;

	@Schema(description = "发货备注（可选；写入发货单 delivery_remark 与订单流程日志）", example = "已打包")
	public Object delivery_remark;

	@Schema(
			description = "发货凭证图片（可选；null → \"[]\"；字符串原样透传；其他值 JSON 序列化，失败 → \"[]\"；写入发货单与流程日志 pics）",
			example = "[\"https://example.com/delivery/1.jpg\"]")
	public Object delivery_pics;

	@Schema(
			description = "仅发剩余数量（可选；batch 时 \"1\" 生效：每行发 num−已发−已取消，≤0 跳过；"
					+ "无商品行 → 422「订单商品明细不存在」；全部已发 → 422「没有可发货的商品」）",
			example = "0")
	public Object upload_remaining;
}