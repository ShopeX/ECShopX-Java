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
 * 仅 OpenAPI 文档；H5 获取线下付款凭证业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 唯一可证文案（front WxappOrderController.getOfflineVoucher）：订单号缺少！（order_id query 缺失/null/空白；
 * 注意该检查先于 claims company_id/user_id 校验）。
 * 非 Long/查无/非本人不报错，走 [] 空数组成功形态。
 */
@Schema(
		name = "OrdersFrontOfflineVoucherBizFailEnvelope",
		description = "获取凭证业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontOfflineVoucherBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOfflineVoucherBizFailDataDoc data;

	@Schema(name = "OrdersFrontOfflineVoucherBizFailData")
	public static class OrdersFrontOfflineVoucherBizFailDataDoc {

		@Schema(description = "错误文案，固定 订单号缺少！", example = "订单号缺少！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}