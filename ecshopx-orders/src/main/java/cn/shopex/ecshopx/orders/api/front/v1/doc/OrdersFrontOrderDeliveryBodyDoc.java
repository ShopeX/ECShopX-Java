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
 * 仅 OpenAPI 文档；H5 自配送发货请求体（{@code @FlexibleBody(required=false) Map}，
 * WxappOrderController.delivery：query/form 参数 map 与 body 合并，**同名键 body 覆盖 query**；
 * JSON / multipart / x-www-form-urlencoded 三 mediaType 等价）。
 * 证据：WxappOrderDeliveryService.delivery（order_id 必填断言）+
 * AdminNormalOrderDeliveryCoreService.deliveryNormalPhysical（其余键，与后台订单发货共用核心）。
 * 读取 10 用户键：order_id（必填）、delivery_type/delivery_corp/delivery_code（进入核心后必填；
 * delivery_code 在 merchant 自配单可省，Redis 自动生成 yyyyMMdd#_n）、sepInfo（sep 必填）、
 * self_delivery_status/self_delivery_operator_id（merchant 自配必填，本接口门禁仅放行 merchant 单）、
 * delivery_remark/delivery_pics/upload_remaining（可选）。
 * company_id/operator_type=user/operator_id=claims.user_id/supplier_id=0 由登录态强制覆写；
 * logi_name 由 delivery_corp 查 logistics 派生；user_id 核心内取订单行——均非入参。
 * 全部校验失败 ResourceException → DINGO 嵌入 422（HTTP 仍 200）。
 */
@Schema(
		name = "OrdersFrontOrderDeliveryBody",
		description = "自配送发货请求体（order_id/delivery_type/delivery_corp 必填；delivery_code merchant 自配可省自动生成；sep 加 sepInfo；merchant 加 self_delivery_status/self_delivery_operator_id）")
public class OrdersFrontOrderDeliveryBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（**必填**；键缺失/null/空白 → 嵌入 422「订单号缺少！」；非 Long → 按 0 查无 → 「此订单不存在！」）",
			example = "202612070001")
	public Object order_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发货类型（**必填**；缺失/空白 → 422「缺少类型」；batch 整单 / sep 拆单，大小写不敏感；"
					+ "其余非空值无枚举校验，拆单分支空指针 → 500）",
			example = "batch")
	public Object delivery_type;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "快递公司编码（**必填**；缺失/空白 → 422「缺少快递公司」；查 logistics 派生 logi_name，发货单 corp_name 按公司物流配置解析，缺省「其他」）",
			example = "SF")
	public Object delivery_corp;

	@Schema(
			description = "物流单号（**merchant 自配单可省**：空白 → Redis DeliveryNo 自增自动生成 yyyyMMdd#_n（按公司+distributor_id 分桶）；"
					+ "非 merchant 单缺失/空白 → 422「缺少物流单号」；本接口门禁仅放行 merchant 单，实际可省）",
			example = "20261207#_1")
	public Object delivery_code;

	@Schema(
			description = "拆单发货信息（delivery_type=sep 时**必填**，缺失 → 422「缺少拆单发货信息」；"
					+ "JSON 数组字符串，元素读 id（订单商品行 ID，缺失/非数字 → 422「缺少订单id」）与"
					+ " delivery_num（正整数 ^[1-9][0-9]*$；缺失/空白 → 422「发货商品数量格式错误」；非法 → 422「发货商品数量错误」；"
					+ "大于剩余可发数量 → 422「发货商品数量{num}大于购买数量{remain}」）；"
					+ "null/空白/解析失败/空数组 → 422「拆单信息不正确」；行不存在 → 422「发货商品不正确」；"
					+ "行已发货 → 422「发货商品已发货」；含供应商行（本接口 supplier_id 恒 0）→ 422「供应商商品请由供应商发货」）",
			example = "[{\"id\":1,\"delivery_num\":2}]")
	public Object sepInfo;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "自配送状态（merchant 自配单**必填**；空白 → 422「自配送订单发货必须选择配送状态」；"
					+ "整单发货完成时写入订单 self_delivery_status；域枚举 CONFIRMING/RECEIVEORDER/PACKAGED/DELIVERING/DONE/NOTMERCHANT）",
			example = "DELIVERING")
	public Object self_delivery_status;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "自配送员 ID（merchant 自配单**必填** >0；缺失/非法/≤0 → 422「自配送订单发货必须选择配送员」；"
					+ "写入发货单与订单 self_delivery_operator_id）",
			example = "1")
	public Object self_delivery_operator_id;

	@Schema(description = "发货备注（可选；写入发货单 delivery_remark 与订单流程日志）", example = "已打包")
	public Object delivery_remark;

	@Schema(
			description = "发货凭证图片（可选；null → \"[]\"；字符串原样透传；其他值 JSON 序列化，失败 → \"[]\"；写入发货单 delivery_pics 与流程日志 pics）",
			example = "[\"https://example.com/delivery/1.jpg\"]")
	public Object delivery_pics;

	@Schema(
			description = "仅发剩余数量（可选；batch 时 \"1\" 生效：每行发 num−已发−已取消，≤0 跳过；"
					+ "无商品行 → 422「订单商品明细不存在」；全部已发 → 422「没有可发货的商品」；其余值按每行 num 全量发货）",
			example = "0")
	public Object upload_remaining;
}