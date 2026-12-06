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
 * 仅 OpenAPI 文档；H5 订单详情新业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案：无此类型订单！（effectiveOrderType 三管道之外）；添加失败（CZ 充值单号空白/deposit_trade 查无）。
 * 归属不符 → data=[]（**不报错**，见成功信封）。
 */
@Schema(
		name = "OrdersFrontOrderDetailNewBizFailEnvelope",
		description = "订单详情新业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontOrderDetailNewBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOrderDetailNewBizFailDataDoc data;

	@Schema(name = "OrdersFrontOrderDetailNewBizFailData")
	public static class OrdersFrontOrderDetailNewBizFailDataDoc {

		@Schema(description = "错误文案（无此类型订单！ / 添加失败）", example = "无此类型订单！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}