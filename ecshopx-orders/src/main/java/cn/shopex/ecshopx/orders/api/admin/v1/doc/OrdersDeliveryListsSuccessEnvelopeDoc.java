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
 * 仅 OpenAPI 文档；发货单列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(rows)}，
 * DeliveryController.lists）。data 为发货单行数组：
 * 行恒 17 键（AdminDeliveryListsService.toRowMap:120-140，orders_delivery 行；
 * **delivery_time 为格式化字符串** yyyy-MM-dd HH:mm:ss Asia/Shanghai，null 按 0 → 1970-01-01 08:00:00）
 * + **条件键 supplier_name**（仅 supplier_id>0 的行追加，:101-109；supplier 查无 → 空串）。
 * 过滤：order_id 缺失/空白 → IS NULL；数字 → 精确；非数字 → 按 0；supplier 会话追加 supplier_id=operator_id（超 int → -1）。
 * **只读**：SELECT orders_delivery + 条件 SELECT supplier；无 DB 写/异步/第三方；GET 不触发 @ShopLog。
 * 本方法无 BadRequest/Resource 路径（无嵌入 422）；失败仅 @Activated(order.delivery.lists)（HTTP 200 嵌入 500）、
 * 真实 401/403/500。
 */
@Schema(name = "OrdersDeliveryListsSuccessEnvelope")
public class OrdersDeliveryListsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发货单行数组（行恒 17 键 + 条件键 supplier_name；无匹配 → []）")
	public List<OrdersDeliveryListsRowDoc> data;

	/** 发货单行。证据：toRowMap:122-138 + supplier_name 条件追加 :108；类型见 OrdersDelivery 域。 */
	@Schema(name = "OrdersDeliveryListsRow")
	public static class OrdersDeliveryListsRowDoc {

		@Schema(description = "发货单主键", example = "1")
		public Long orders_delivery_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "供应商 ID", example = "0")
		public Integer supplier_id;

		@Schema(description = "订单号（可 null；缺失 order_id 入参时仅返回 null 行）", example = "202311010001")
		public Long order_id;

		@Schema(description = "用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "快递公司编码", example = "SF")
		public String delivery_corp;

		@Schema(description = "快递公司名称", example = "顺丰")
		public String delivery_corp_name;

		@Schema(description = "快递单号", example = "SF1234567890")
		public String delivery_code;

		@Schema(description = "发货时间（**格式化字符串** yyyy-MM-dd HH:mm:ss，Asia/Shanghai；null 按 0 → 1970-01-01 08:00:00）", example = "2023-11-14 22:13:20")
		public String delivery_time;

		@Schema(description = "快递代码来源（可 null）", example = "kuaidi100")
		public String delivery_corp_source;

		@Schema(description = "收货人手机号（可 null）", example = "13800000000")
		public String receiver_mobile;

		@Schema(description = "包裹类型：batch 整单 / sep 拆单（可 null）", example = "batch")
		public String package_type;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
		public Integer updated;

		@Schema(description = "自配送员 ID（可 null）", example = "0")
		public Long self_delivery_operator_id;

		@Schema(description = "配送备注（可 null）", example = "已打包")
		public String delivery_remark;

		@Schema(description = "配送图片 JSON 字符串（可 null）", example = "[]")
		public String delivery_pics;

		@Schema(description = "供应商名称（**条件键**：仅 supplier_id>0 的行存在；supplier 查无 → 空串）", example = "示例供应商")
		public String supplier_name;
	}
}