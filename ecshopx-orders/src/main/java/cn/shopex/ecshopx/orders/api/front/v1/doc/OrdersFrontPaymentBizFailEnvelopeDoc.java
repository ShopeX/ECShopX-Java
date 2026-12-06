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
 * 仅 OpenAPI 文档；H5 发起支付业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（OrderPrescriptionPaymentGuardService / DepositTradeWxappPaymentService / OrdersPaymentDoPaymentService）：
 * 处方药商品请先开方 / 处方单已作废 / 处方单待审核 / 处方单审核未通过（处方门禁）；
 * 添加失败（CZ deposit_trade 查无）；支付失败（通道统一下单失败）；积分不足（point 通道）；
 * 交易单不存在 / 交易单状态更新失败（trade 回写）；请先配置支付信息 / 不支持支付服务，请联系商家（通道配置缺失）。
 * **嵌入 400**：参数/订单/通道校验系列（BadRequestException，见 Param400 信封）。
 */
@Schema(
		name = "OrdersFrontPaymentBizFailEnvelope",
		description = "发起支付业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontPaymentBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontPaymentBizFailDataDoc data;

	@Schema(name = "OrdersFrontPaymentBizFailData")
	public static class OrdersFrontPaymentBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "积分不足")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}