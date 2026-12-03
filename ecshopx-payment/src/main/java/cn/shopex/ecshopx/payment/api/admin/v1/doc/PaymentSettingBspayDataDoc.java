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
 * 仅 OpenAPI 文档；支付配置 bspay 分支 data（PaymentSettingReadService:143-148）。
 * 固定键证据 BsPayPaymentSettingWriter（14 键整体写入）。未配置/解析为空 → data=[]。
 */
@Schema(name = "PaymentSettingBspayData")
public class PaymentSettingBspayDataDoc {

	@Schema(description = "sys_id（保存端固定写入，存储原样）", example = "")
	public Object sys_id;

	@Schema(description = "product_id（保存端固定写入，存储原样）", example = "")
	public Object product_id;

	@Schema(description = "rsa_merch_private_key（保存端固定写入，存储原样）", example = "")
	public Object rsa_merch_private_key;

	@Schema(description = "rsa_huifu_public_key（保存端固定写入，存储原样）", example = "")
	public Object rsa_huifu_public_key;

	@Schema(description = "admin_token_no（保存端固定写入，存储原样）", example = "")
	public Object admin_token_no;

	@Schema(description = "pay_channel（保存端固定写入，存储原样）", example = "")
	public Object pay_channel;

	@Schema(description = "wxpay_fee_type（保存端固定写入，存储原样）", example = "")
	public Object wxpay_fee_type;

	@Schema(description = "wx_lite_online（保存端固定写入，存储原样）", example = "")
	public Object wx_lite_online;

	@Schema(description = "wx_pub_online（保存端固定写入，存储原样）", example = "")
	public Object wx_pub_online;

	@Schema(description = "wx_qr_online（保存端固定写入，存储原样）", example = "")
	public Object wx_qr_online;

	@Schema(description = "alipay_fee_type（保存端固定写入，存储原样）", example = "")
	public Object alipay_fee_type;

	@Schema(description = "alipay_call（保存端固定写入，存储原样）", example = "")
	public Object alipay_call;

	@Schema(description = "alipay_qr_online（保存端固定写入，存储原样）", example = "")
	public Object alipay_qr_online;

	@Schema(description = "是否开启（存储原样）", example = "")
	public Object is_open;

}
