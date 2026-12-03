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
 * 仅 OpenAPI 文档；支付配置 icbcpay 分支 data（PaymentSettingReadService:132-142）。
 * 固定键证据 IcbcPayPaymentSettingWriter.write:46-72（putIfPresent 5 键 + is_open 归一 int）。
 * **未配置 → 缺省 {is_open:true}（Boolean，非 []）**；已配置直接透出（无空数组形态）。
 */
@Schema(name = "PaymentSettingIcbcData")
public class PaymentSettingIcbcDataDoc {

	@Schema(description = "工行 appid（保存 putIfPresent 透传）", example = "")
	public Object appid;

	@Schema(description = "工行商户号", example = "")
	public Object mer_id;

	@Schema(description = "设备信息（存储键名即 decive_info）", example = "")
	public Object decive_info;

	@Schema(description = "私钥（原样透出）", example = "")
	public Object private_key;

	@Schema(description = "公钥", example = "")
	public Object public_key;

	@Schema(description = "是否开启（**保存归一 int 0/1**；**未配置时本分支缺省 {is_open:true} 布尔**，非 []）", example = "1")
	public Integer is_open;

}
