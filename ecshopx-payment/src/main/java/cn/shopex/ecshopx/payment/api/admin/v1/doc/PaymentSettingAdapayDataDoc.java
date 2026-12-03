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
 * 仅 OpenAPI 文档；支付配置 adapay 分支 data（PaymentSettingReadService:114-119，sharedStringRedis）。
 * 固定键证据 AdapayPaymentSettingWriter.write:52-72（copy 20 键 + is_open = 21 键）。未配置/解析为空 → data=[]。
 */
@Schema(name = "PaymentSettingAdapayData")
public class PaymentSettingAdapayDataDoc {

	@Schema(description = "app_id（保存端 copy 透传，存储原样）", example = "")
	public Object app_id;

	@Schema(description = "test_api_key（保存端 copy 透传，存储原样）", example = "")
	public Object test_api_key;

	@Schema(description = "live_api_key（保存端 copy 透传，存储原样）", example = "")
	public Object live_api_key;

	@Schema(description = "rsa_private_key（保存端 copy 透传，存储原样）", example = "")
	public Object rsa_private_key;

	@Schema(description = "pay_channel（保存端 copy 透传，存储原样）", example = "")
	public Object pay_channel;

	@Schema(description = "wxpay_fee_type（保存端 copy 透传，存储原样）", example = "")
	public Object wxpay_fee_type;

	@Schema(description = "wx_pub_online（保存端 copy 透传，存储原样）", example = "")
	public Object wx_pub_online;

	@Schema(description = "wx_pub_offline（保存端 copy 透传，存储原样）", example = "")
	public Object wx_pub_offline;

	@Schema(description = "wx_lite_online（保存端 copy 透传，存储原样）", example = "")
	public Object wx_lite_online;

	@Schema(description = "wx_lite_offline（保存端 copy 透传，存储原样）", example = "")
	public Object wx_lite_offline;

	@Schema(description = "wx_scan（保存端 copy 透传，存储原样）", example = "")
	public Object wx_scan;

	@Schema(description = "alipay_fee_type（保存端 copy 透传，存储原样）", example = "")
	public Object alipay_fee_type;

	@Schema(description = "alipay_qr_online（保存端 copy 透传，存储原样）", example = "")
	public Object alipay_qr_online;

	@Schema(description = "alipay_qr_offline（保存端 copy 透传，存储原样）", example = "")
	public Object alipay_qr_offline;

	@Schema(description = "alipay_scan（保存端 copy 透传，存储原样）", example = "")
	public Object alipay_scan;

	@Schema(description = "alipay_lite_online（保存端 copy 透传，存储原样）", example = "")
	public Object alipay_lite_online;

	@Schema(description = "alipay_lite_offline（保存端 copy 透传，存储原样）", example = "")
	public Object alipay_lite_offline;

	@Schema(description = "alipay_call（保存端 copy 透传，存储原样）", example = "")
	public Object alipay_call;

	@Schema(description = "ali_pub_off_b2b（保存端 copy 透传，存储原样）", example = "")
	public Object ali_pub_off_b2b;

	@Schema(description = "ali_pub_online_b2b（保存端 copy 透传，存储原样）", example = "")
	public Object ali_pub_online_b2b;

	@Schema(description = "是否开启（存储原样）", example = "")
	public Object is_open;

}
