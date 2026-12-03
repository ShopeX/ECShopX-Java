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


package cn.shopex.ecshopx.payment.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；支付配置 wxpay 分支 data（PaymentSettingReadService:96-102）。
 * 固定键证据 WxpayPaymentSettingWriter.write:63-107（10 键整体覆盖写入）
 * + WxpayPaymentSettingAdminReadSupport.enrichAdminDisplayFields:35-52（cert_name/cert_url/cert_key_name/cert_key_url 4 条件键）
 * = 14 键上限。未配置/解析为空 → data=[]。**cert/cert_key/key 原样透出不脱敏**。
 */
@Schema(name = "PaymentSettingWxpayData")
public class PaymentSettingWxpayDataDoc {

	@Schema(description = "公众账号 ID（保存必填）", example = "wx1234567890")
	public String app_id;

	@Schema(description = "商户号（保存必填）", example = "1900000001")
	public String merchant_id;

	@Schema(description = "API 密钥（保存必填；原样透出不脱敏）", example = "APIKEY32CHARS")
	public String key;

	@Schema(description = "是否服务商模式（存储原样；\"true\" 时保存校验服务商两键）", example = "false")
	public Object is_servicer;

	@Schema(description = "服务商商户号（可 null）", example = "null")
	public Object servicer_merchant_id;

	@Schema(description = "服务商 appid（可 null）", example = "null")
	public Object servicer_app_id;

	@Schema(description = "是否开启（存储原样，可能布尔或字符串）", example = "true")
	public Object is_open;

	@Schema(description = "APP 应用 appid（可 null）", example = "null")
	public Object app_app_id;

	@Schema(description = "商户证书 apiclient_cert.pem 内容（保存必填；原样透出）", example = "-----BEGIN CERTIFICATE-----...")
	public String cert;

	@Schema(description = "商户证书密钥 apiclient_key.pem 内容（保存必填；原样透出）", example = "-----BEGIN PRIVATE KEY-----...")
	public String cert_key;

	@Schema(description = "【条件键：cert 非空白】恒 apiclient_cert.pem", example = "apiclient_cert.pem")
	public String cert_name;

	@Schema(description = "【条件键：cert 非空白且 merchant_id 非空白】/data/httpd/storage/app/wechatPayment/{merchant_id}/apiclient_cert.pem", example = "/data/httpd/storage/app/wechatPayment/1900000001/apiclient_cert.pem")
	public String cert_url;

	@Schema(description = "【条件键：cert_key 非空白】恒 apiclient_key.pem", example = "apiclient_key.pem")
	public String cert_key_name;

	@Schema(description = "【条件键：cert_key 非空白且 merchant_id 非空白】同前缀 key 文件", example = "/data/httpd/storage/app/wechatPayment/1900000001/apiclient_key.pem")
	public String cert_key_url;

}
