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
 * 仅 OpenAPI 文档；H5 修改线下付款凭证业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（WxappOfflinePaymentUpdateVoucherService）：
 * 凭证id缺少！/订单号缺少！/收款账户id缺少！（必填正 Long 校验）；凭证图片缺少！（null/空数组/解析失败/元素空白）；
 * 凭证不存在（selectById 查无/company_id/order_id 不匹配）；订单不存在；订单已支付，请勿重复操作（order_status≠NOTPAY）；
 * 订单支付方式错误（pay_type≠offline_pay）；订单用户错误（归属校验失败）；不能修改凭证（check_status≠2）；
 * 收款账户不存在；未查询到更新数据（凭证 UPDATE 0 行/重读查无/订单 UPDATE 0 行）。
 */
@Schema(
		name = "OrdersFrontOfflineUpdateVoucherBizFailEnvelope",
		description = "修改凭证业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontOfflineUpdateVoucherBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOfflineUpdateVoucherBizFailDataDoc data;

	@Schema(name = "OrdersFrontOfflineUpdateVoucherBizFailData")
	public static class OrdersFrontOfflineUpdateVoucherBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 12 条）", example = "不能修改凭证")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}