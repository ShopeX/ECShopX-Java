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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；退款单状态 data（**ApiResult&lt;Object&gt; 五形态**，
 * OrderStateInfoPayOrderInfoService.getRefundOrderInfo:146-205）：
 * ① wxpay/wxpaypc/wxpayh5/wxpayjs/wxpayapp/wxpaypos → 微信 V2 **refundquery** 响应 XML 顶层子元素扁平字符串 Map
 * （refund_count/refund_status_$n 等退款查询键 + 通用通信键；distributor 取 aftersales_refund 首行〔跨公司〕，查无 0）；
 * ② alipay 系与 point/deposit/hfpay/offline_pay/pos → **恒 []**；③ **adapay/bspay 也恒 []**（与支付单状态不同）；
 * ④ chinaums → 公司内退款单查无 → 嵌入 400「退款单不存在」、refund_id 空 → 400「退款缺少 refund_id」，
 * 否则银联商务退款查询响应顶层键 Map；⑤ paypal → refund_id 空 → {id,status:ERROR,error:缺少 refund_id，无法查询 PayPal 退款}；
 * 否则 v2 refunds 原生 Map（失败同 ERROR 3 键）。本 schema 以微信 refundquery 扁平 Map 形态建模。
 */
@Schema(
		name = "OrdersRefundOrderInfoData",
		description =
				"退款单状态（多形态：微信 refundquery 扁平字符串 Map〔本 schema〕/ []〔含 adapay/bspay〕/ "
						+ "银联顶层键 Map / PayPal refunds 原生 Map 或 {id,status:ERROR,error}）")
public class OrdersRefundOrderInfoDataDoc {

	@Schema(description = "通信标识：SUCCESS/FAIL（微信 refundquery 顶层键，下同；键集合随通道响应变化）", example = "SUCCESS")
	public String return_code;

	@Schema(description = "通信错误信息（可空串）", example = "OK")
	public String return_msg;

	@Schema(description = "业务结果：SUCCESS/FAIL", example = "SUCCESS")
	public String result_code;

	@Schema(description = "错误代码（失败时）", example = "REFUNDNOTEXIST")
	public String err_code;

	@Schema(description = "错误代码描述（失败时）", example = "退款订单查询失败")
	public String err_code_des;

	@Schema(description = "公众账号 ID", example = "wx1234567890")
	public String appid;

	@Schema(description = "商户号", example = "1900000109")
	public String mch_id;

	@Schema(description = "随机字符串", example = "5K8264ILTKCH16CQ")
	public String nonce_str;

	@Schema(description = "签名", example = "C380BEC2BFD727A4B6845133519F3AD6")
	public String sign;

	@Schema(description = "微信交易单号", example = "4200001234202311010001")
	public String transaction_id;

	@Schema(description = "商户交易单号", example = "1001")
	public String out_trade_no;

	@Schema(description = "订单金额（分，字符串）", example = "9900")
	public String total_fee;

	@Schema(description = "退款总金额（分，字符串）", example = "9900")
	public String refund_fee;

	@Schema(description = "退款笔数（字符串）", example = "1")
	public String refund_count;

	@Schema(description = "商户退款单号（首笔，= 入参 refund_bn；多笔时另有 refund_out_refund_no_$n 动态键）", example = "20231101000101")
	public String out_refund_no_0;

	@Schema(description = "微信退款单号（首笔；多笔时 refund_id_$n 动态键）", example = "50000000382019052709732678859")
	public String refund_id_0;

	@Schema(description = "退款状态（首笔）：SUCCESS/REFUNDCLOSE/PROCESSING/CHANGE", example = "SUCCESS")
	public String refund_status_0;

	@Schema(description = "退款金额（首笔，分，字符串）", example = "9900")
	public String refund_fee_0;
}