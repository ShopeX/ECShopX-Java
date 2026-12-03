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
 * 仅 OpenAPI 文档；支付配置列表元素（AdminPaymentSettingListService.getPaymentSettingList:64-119）。
 * 三种行：adapay 行 3 键（pay_type_code=adapay/pay_channel=wx_lite/pay_type_name=微信支付；
 * 条件：adapay 配置非空且 is_open 真值〔非 "0"/非空白即真〕且开户 step=4；distributor_id=0 平台，
 * &gt;0 须 adapay_member distributor 审核 E 存在）；
 * wxpay 行 2 键（**仅 adapay 行未加入时**评估：wxpay Redis 配置 is_open Boolean true 或字符串 "true"）；
 * hfpay 行 2 键（hfPaymentSetting is_open 字符串严格 "true"；pay_type_name 同为「微信支付」）。
 * 列表 0-2 元素（adapay/wxpay 互斥 + hfpay 独立追加）。
 */
@Schema(name = "PaymentSettingListItem", description = "支付配置列表行（adapay 3 键 / wxpay・hfpay 2 键）")
public class PaymentSettingListItemDoc {

	@Schema(description = "支付方式编码（adapay/wxpay/hfpay）",
			allowableValues = {"adapay", "wxpay", "hfpay"}, example = "wxpay")
	public String pay_type_code;

	@Schema(description = "【条件键：仅 adapay 行】支付渠道（恒 wx_lite）", example = "wx_lite")
	public String pay_channel;

	@Schema(description = "支付方式名称（三种行均为「微信支付」）", example = "微信支付")
	public String pay_type_name;
}