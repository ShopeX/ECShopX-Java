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
 * 仅 OpenAPI 文档；支付配置 hfpay 分支 data（PaymentSettingReadService:109-113 →
 * HfPayPaymentSettingService.loadForAdminPaymentSettingGet:101-144）。
 * 固定键证据 HfPayPaymentSettingWriter（7 键）+ 证书展示 6 条件键（storage-root 配置且 mer_cust_id 非空白；
 * 证书同步失败仅记日志跳过，不阻断）。未配置/解析失败 → data=[]（**本分支不抛「汇付天下参数未配置」**）。
 */
@Schema(name = "PaymentSettingHfpayData")
public class PaymentSettingHfpayDataDoc {

	@Schema(description = "汇付商户号", example = "6666000000000001")
	public Object mer_cust_id;

	@Schema(description = "汇付账户号", example = "")
	public Object acct_id;

	@Schema(description = "证书密码（原样透出）", example = "")
	public Object pfx_password;

	@Schema(description = "是否开启（存储原样）", example = "true")
	public Object is_open;

	@Schema(description = "商户 pfx 证书内容（原样透出）", example = "")
	public Object pfx_file;

	@Schema(description = "CA 证书内容", example = "")
	public Object ca_pfx_file;

	@Schema(description = "OCA31 证书内容", example = "")
	public Object oca31_pfx_file;

	@Schema(description = "【条件键：storage-root 配置且 mer_cust_id 非空白】恒 cfca.pfx", example = "cfca.pfx")
	public String pfx_file_name;

	@Schema(description = "【条件键：同上】{storage-root}/chinapnrPayment/{mer_cust_id}/cfca.pfx 绝对路径", example = "/data/storage/chinapnrPayment/6666000000000001/cfca.pfx")
	public String pfx_file_url;

	@Schema(description = "【条件键：同上】恒 CFCA_ACS_CA.cer", example = "CFCA_ACS_CA.cer")
	public String ca_pfx_file_name;

	@Schema(description = "【条件键：同上】CA 证书绝对路径", example = "/data/storage/chinapnrPayment/6666000000000001/CFCA_ACS_CA.cer")
	public String ca_pfx_file_url;

	@Schema(description = "【条件键：同上】恒 CFCA_ACS_OCA31.cer", example = "CFCA_ACS_OCA31.cer")
	public String oca31_pfx_file_name;

	@Schema(description = "【条件键：同上】OCA31 证书绝对路径", example = "/data/storage/chinapnrPayment/6666000000000001/CFCA_ACS_OCA31.cer")
	public String oca31_pfx_file_url;

}
