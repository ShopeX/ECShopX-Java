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


package cn.shopex.ecshopx.datacube.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；配送员统计 data（恒 5 键：order_count/self_delivery 订单聚合 + aftersales 聚合；BigDecimal 金额；Asia/Shanghai 日界）。
 */
@Schema(name = "DatacubeDeliveryStaffData")
public class DatacubeDeliveryStaffDataDoc {

	@Schema(description = "完成配送订单数", example = "0")
	public Long order_count;

	@Schema(description = "订单总额（BigDecimal）", example = "0")
	public java.math.BigDecimal total_fee_count;

	@Schema(description = "自配送运费合计（BigDecimal）", example = "0")
	public java.math.BigDecimal self_delivery_fee_count;

	@Schema(description = "售后单数", example = "0")
	public Long aftersales_count;

	@Schema(description = "退款合计（BigDecimal）", example = "0")
	public java.math.BigDecimal refund_fee_count;
}
