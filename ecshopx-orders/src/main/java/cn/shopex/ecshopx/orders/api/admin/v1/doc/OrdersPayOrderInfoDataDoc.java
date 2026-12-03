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
 * 仅 OpenAPI 文档；支付单状态 data（**ApiResult&lt;Object&gt; 五形态**，
 * OrderStateInfoPayOrderInfoService.getPayOrderInfo:91-144）：
 * ① wxpay/wxpaypc/wxpayh5/wxpayjs/wxpayapp/wxpaypos → 微信 V2 orderquery 响应 XML **顶层子元素扁平 Map（值全字符串）**
 * （parseWechatOrderQueryXmlToMap:301-329；键名运行时决定，证实键见字段描述与 example；trade 查无也可用 stub 查询）；
 * ② alipay 系（alipay/alipayh5/alipayapp/alipaypos/alipaymini）与 point/deposit/hfpay/offline_pay/pos → **恒 []**；
 * ③ adapay/bspay → **JSON 字符串**（通道查询 data 节点序列化原样透传；transaction_id 空 → []）；
 * ④ chinaums → 银联商务 /query 响应 JSON 顶层键 Map（透传）；
 * ⑤ paypal → PayPal legacy payment / v2 order 原生 Map（失败 → {id,status:ERROR,error}）。
 * 本 schema 以微信扁平 Map 形态建模（其余形态见 @Operation description 与 examples）。
 */
@Schema(
		name = "OrdersPayOrderInfoData",
		description =
				"支付单状态（多形态：微信扁平字符串 Map〔本 schema〕/ [] / 通道 JSON 字符串〔adapay/bspay〕/ "
						+ "银联顶层键 Map / PayPal 原生 Map 或 {id,status:ERROR,error}）")
public class OrdersPayOrderInfoDataDoc {

	@Schema(description = "通信标识：SUCCESS/FAIL（微信 orderquery 顶层键，下同；键集合随通道响应变化）", example = "SUCCESS")
	public String return_code;

	@Schema(description = "通信错误信息（可空串）", example = "OK")
	public String return_msg;

	@Schema(description = "公众账号 ID", example = "wx1234567890")
	public String appid;

	@Schema(description = "商户号", example = "1900000109")
	public String mch_id;

	@Schema(description = "随机字符串", example = "5K8264ILTKCH16CQ")
	public String nonce_str;

	@Schema(description = "签名", example = "C380BEC2BFD727A4B6845133519F3AD6")
	public String sign;

	@Schema(description = "业务结果：SUCCESS/FAIL", example = "SUCCESS")
	public String result_code;

	@Schema(description = "错误代码（失败时）", example = "ORDERNOTEXIST")
	public String err_code;

	@Schema(description = "错误代码描述（失败时）", example = "此交易单号不存在")
	public String err_code_des;

	@Schema(description = "交易状态：SUCCESS/REFUND/NOTPAY/CLOSED/REVOKED/USERPAYING/PAYERROR", example = "SUCCESS")
	public String trade_state;

	@Schema(description = "交易状态描述", example = "支付成功")
	public String trade_state_desc;

	@Schema(description = "微信交易单号", example = "4200001234202311010001")
	public String transaction_id;

	@Schema(description = "商户交易单号（= 入参 trade_id）", example = "1001")
	public String out_trade_no;

	@Schema(description = "用户标识", example = "oABC123")
	public String openid;

	@Schema(description = "交易类型：JSAPI/NATIVE/APP/MWEB/MICROPAY", example = "MICROPAY")
	public String trade_type;

	@Schema(description = "付款银行", example = "CFT")
	public String bank_type;

	@Schema(description = "订单金额（分，字符串）", example = "9900")
	public String total_fee;

	@Schema(description = "现金支付金额（分，字符串）", example = "9900")
	public String cash_fee;

	@Schema(description = "货币类型", example = "CNY")
	public String fee_type;

	@Schema(description = "支付完成时间 yyyyMMddHHmmss", example = "20231101120000")
	public String time_end;

	@Schema(description = "附加数据（company_id/pay_type 回传串）", example = "company_id%3D1%26pay_type%3Dwxpaypos")
	public String attach;
}