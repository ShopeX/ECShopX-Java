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
 * 仅 OpenAPI 文档；支付配置 offline_pay 分支 data（PaymentSettingReadService:120-131）。
 * 固定键证据 OfflinePayPaymentSettingWriter（5 键）；pay_name 可被语言覆盖 Redis 键覆写（country_code 切片）。
 * 未配置/解析为空 → data=[]。
 */
@Schema(name = "PaymentSettingOfflineData")
public class PaymentSettingOfflineDataDoc {

	@Schema(description = "线下支付名称（语言覆盖键存在时覆写）", example = "线下支付")
	public String pay_name;

	@Schema(description = "支付提示（存储原样）", example = "")
	public Object pay_tips;

	@Schema(description = "支付说明（存储原样）", example = "")
	public Object pay_desc;

	@Schema(description = "自动取消时间（存储原样）", example = "")
	public Object auto_cancel_time;

	@Schema(description = "是否开启（存储原样）", example = "true")
	public Object is_open;

}
