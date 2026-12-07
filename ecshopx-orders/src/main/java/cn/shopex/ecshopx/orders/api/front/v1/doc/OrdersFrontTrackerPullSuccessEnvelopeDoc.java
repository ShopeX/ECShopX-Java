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

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersDeliveryDetailsSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 物流跟踪成功信封（标准 ApiResult，front WxappOrderController.trackerpull）。
 * 证据：WxappOrderTrackerPullService.trackerpull —— **data 三种数组形态**：
 * 1) 快递轨迹（默认）：元素恒 2 键 AcceptTime/AcceptStation（复用后台 OrdersDeliveryDetailsTraceRow；
 *    顺丰 BSP 优先 → kdniao/kuaidi100；查询异常 → 占位）；
 * 2) **占位轨迹**：非本人（user_id 字符串不等）/delivery_corp 或 delivery_code 空白/查询异常 →
 *    恒单元素 [{AcceptTime:当前时间 yyyy-MM-dd HH:mm:ss, AcceptStation:"暂无物流信息"}]；
 * 3) **merchant 自配时间线**（receipt_type=merchant）：元素恒 5 键 {time,msg,level,delivery_remark,pics}
 *   （is_show=true 流程日志，remarks 解密，created ASC；见 OrdersFrontTrackerMerchantEnvelope）。
 * 副作用：第三方快递查询（顺丰 BSP/快递鸟/快递100）+ 只读 SELECT/Redis；无 DB 写。
 */
@Schema(name = "OrdersFrontTrackerPullSuccessEnvelope")
public class OrdersFrontTrackerPullSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(implementation = OrdersDeliveryDetailsSuccessEnvelopeDoc.OrdersDeliveryDetailsTraceRowDoc.class),
			arraySchema = @Schema(
					description = "快递轨迹数组（元素恒 2 键；非本人/无单号/异常 → 单元素占位「暂无物流信息」；merchant 自配走 5 键时间线形态）"))
	public List<OrdersDeliveryDetailsSuccessEnvelopeDoc.OrdersDeliveryDetailsTraceRowDoc> data;

	/** merchant 自配时间线形态信封（同 200 响应 oneOf 第二分支）。 */
	@Schema(name = "OrdersFrontTrackerMerchantEnvelope", description = "物流跟踪 merchant 自配时间线信封（data 元素恒 5 键）")
	public static class OrdersFrontTrackerMerchantEnvelopeDoc {

		@Schema(description = "业务码，成功固定 200", example = "200")
		public Integer code;

		@Schema(description = "提示文案，成功固定 success", example = "success")
		public String msg;

		@ArraySchema(
				schema = @Schema(implementation = OrdersFrontTrackerMerchantRowDoc.class),
				arraySchema = @Schema(description = "自配时间线（is_show=true 流程日志；created ASC, id DESC）"))
		public List<OrdersFrontTrackerMerchantRowDoc> data;
	}

	/** 时间线节点 5 键。证据：OrderDeliveryTimelineService.node + buildMerchantSelfDeliveryTrackerEntries。 */
	@Schema(name = "OrdersFrontTrackerMerchantRow")
	public static class OrdersFrontTrackerMerchantRowDoc {

		@Schema(description = "节点时间（Unix 秒；日志 create_time，null → 0）", example = "1765123200")
		public Integer time;

		@Schema(description = "节点文案（日志 remarks 解密明文）", example = "配送中")
		public String msg;

		@Schema(description = "节点级别（自配日志恒 1；dada 接单节点 0）", example = "1")
		public Integer level;

		@Schema(description = "配送备注（日志 delivery_remark；null → 空串）", example = "")
		public String delivery_remark;

		@Schema(description = "配送图片（日志 pics JSON 解码；空白/失败 → []）", example = "[]")
		public List<Object> pics;
	}
}