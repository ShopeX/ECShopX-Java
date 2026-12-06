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
 * 仅 OpenAPI 文档；H5 打包确认成功信封（标准 ApiResult，front WxappOrderController.confirmDeliveryPackag）。
 * 证据：控制器恒返回 data={status:true}（服务成功后）。
 * 前置校验（AdminConfirmDeliveryPackagService）：仅 normal 实体族（supplier_order/service 系/bargain 系/membercard
 * → 422 不支持该订单类型）；self_delivery_status=DELIVERING/DONE → 422 当前状态不可以确认打包。
 * 副作用（@Transactional）：normal_orders.self_delivery_status=PACKAGED/update_time 回写（非 1 行 → 422 订单不存在）
 * + 流程日志 publish（商家已打包，operator_type=system/operator_id=0，is_show=true）；无异步/第三方调用。
 */
@Schema(name = "OrdersFrontDeliveryPackagConfirmSuccessEnvelope")
public class OrdersFrontDeliveryPackagConfirmSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "打包确认结果（恒 1 键）")
	public OrdersFrontDeliveryPackagConfirmDataDoc data;

	@Schema(name = "OrdersFrontDeliveryPackagConfirmData")
	public static class OrdersFrontDeliveryPackagConfirmDataDoc {

		@Schema(description = "恒 true", example = "true")
		public Boolean status;
	}
}