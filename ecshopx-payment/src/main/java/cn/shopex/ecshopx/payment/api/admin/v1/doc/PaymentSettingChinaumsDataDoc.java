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
 * 仅 OpenAPI 文档；支付配置 chinaumspay 分支 data（PaymentSettingReadService:149-155）。
 * 固定键证据 ChinaumsPaymentSettingWriter（9 键）。subKey：dealer 会话 → dealer_{operator_id}；
 * distributor_id>0 → distributor_{id}；否则平台 ""。未配置/解析为空 → data=[]。
 */
@Schema(name = "PaymentSettingChinaumsData")
public class PaymentSettingChinaumsDataDoc {

	@Schema(description = "银联商务商户号 mid", example = "")
	public Object mid;

	@Schema(description = "终端号 tid", example = "")
	public Object tid;

	@Schema(description = "企业 ID（存储键名无下划线）", example = "")
	public Object enterpriseid;

	@Schema(description = "费率", example = "")
	public Object rate;

	@Schema(description = "密码（原样透出）", example = "")
	public Object password;

	@Schema(description = "开户行名", example = "")
	public Object bank_name;

	@Schema(description = "开户行编码", example = "")
	public Object bank_code;

	@Schema(description = "银行账号", example = "")
	public Object bank_account;

	@Schema(description = "是否开启（存储原样）", example = "true")
	public Object is_open;

}
