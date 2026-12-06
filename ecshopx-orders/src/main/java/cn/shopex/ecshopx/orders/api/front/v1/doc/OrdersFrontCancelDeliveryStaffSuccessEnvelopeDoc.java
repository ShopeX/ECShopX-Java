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
 * 仅 OpenAPI 文档；H5 取消配送成功信封（标准 ApiResult，front WxappOrderController.cancelDeliveryStaff）。
 * 证据：控制器恒返回 data={status:true}（服务成功后）。
 * 副作用（@Transactional）：normal_orders.self_delivery_operator_id=0/self_delivery_fee=0/
 * self_delivery_status（RECEIVEORDER → CONFIRMING，其他原值）/update_time 回写 + 流程日志（afterCommit）。
 */
@Schema(name = "OrdersFrontCancelDeliveryStaffSuccessEnvelope")
public class OrdersFrontCancelDeliveryStaffSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "取消配送结果（恒 1 键）")
	public OrdersFrontCancelDeliveryStaffDataDoc data;

	@Schema(name = "OrdersFrontCancelDeliveryStaffData")
	public static class OrdersFrontCancelDeliveryStaffDataDoc {

		@Schema(description = "恒 true", example = "true")
		public Boolean status;
	}
}