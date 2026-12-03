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


package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；任务佣金统计行的关联订单元素（PopularizeTaskBrokerageCountListQueryService:195-229）。
 * 恒 7 键；total_fee/order_status/order_status_msg 仅在 orders_normal_orders 查有时写入（查无则缺席）。
 */
@Schema(name = "PopularizeTaskBrokerageCountOrder")
public class PopularizeTaskBrokerageCountOrderDoc {

	@Schema(description = "订单号", example = "O20231115001")
	public String order_id;

	@Schema(description = "下单手机号（orders_normal_orders.mobile 原值，可能为加密串；本端点不掩码 orders.mobile）", example = "null")
	public String mobile;

	@Schema(description = "订单金额（元，BigDecimal 两位；查无订单则不含此键）", example = "12.34")
	public Object total_fee;

	@Schema(description = "订单状态码（查无订单则不含此键）", example = "DONE")
	public String order_status;

	@Schema(description = "订单状态中文（NOTPAY 未支付/CANCEL 已取消/DONE 已完成/PAYED 已支付/REFUND_SUCCESS 已退款 等；查无空串）", example = "已完成")
	public String order_status_msg;

	@Schema(description = "任务聚合状态（wait/finish/close；售后关闭或未到自动关闭时间会重写）", example = "finish")
	public String status;

	@Schema(description = "聚合状态中文（待统计/已完成/关闭/已关闭）", example = "已完成")
	public String status_msg;

}
