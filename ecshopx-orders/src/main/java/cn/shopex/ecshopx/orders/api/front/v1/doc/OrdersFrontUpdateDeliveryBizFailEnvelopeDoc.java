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
 * 仅 OpenAPI 文档；H5 更新自配送业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（控制器 requireDeliveryCorpAndCodeForUpdate / AccessGuard / AdminOrderUpdateDeliveryService / AdminSelfDeliveryStaffFeeService）：
 * 物流公司编码必填 / 物流公司快递号必填（**先于门禁**）；发货单不存在（path 空白/查无/order_id 无效）；
 * 此订单不存在！（guard 订单查无）；订单号为{N}的订单不存在（服务层订单查无）；
 * 选择的配送员不存在，请确认 / 配送员结算方式无效 / 订单不存在（计费路径）；未查询到更新数据（订单 UPDATE 非 1 行）。
 * **嵌入 400**：自配送状态必填/自配送状态无效/配送员标识无效（BadRequestException，见 Param400 信封）；
 * **嵌入 403**：无权操作该单据（门禁，见 Forbidden403 信封）。
 */
@Schema(
		name = "OrdersFrontUpdateDeliveryBizFailEnvelope",
		description = "更新自配送业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontUpdateDeliveryBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontUpdateDeliveryBizFailDataDoc data;

	@Schema(name = "OrdersFrontUpdateDeliveryBizFailData")
	public static class OrdersFrontUpdateDeliveryBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "发货单不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}