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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；退款单详情 offline_refund（{@code AftersalesRefundListService.offlineRefundToMap} 13 键，
 * 源 aftersales_offline_refund，refund_bn 转字符串）。仅 refund_channel=offline 时外层出现本键；
 * 查无线下退款记录时外层值为空数组 []。
 */
@Schema(name = "RefundDetailOfflineRefund", description = "线下退款银行信息（13 键；查无时外层为 []）")
public class RefundDetailOfflineRefundDoc {

	@Schema(description = "自增 id", example = "1")
	public Long id;

	@Schema(description = "申请退款单号（字符串化）", example = "202311270000001")
	public String refund_bn;

	@Schema(description = "订单号", nullable = true, example = "1001")
	public Long order_id;

	@Schema(description = "公司 id", nullable = true, example = "1")
	public Long company_id;

	@Schema(description = "应退金额（分，非积分支付）", nullable = true, example = "100")
	public Integer refund_fee;

	@Schema(description = "收款账户名称", nullable = true, example = "张三")
	public String bank_account_name;

	@Schema(description = "收款银行账号", nullable = true, example = "6222000000000000")
	public String bank_account_no;

	@Schema(description = "收款开户银行", nullable = true, example = "中国工商银行")
	public String bank_name;

	@Schema(description = "退款账户名（付款方，可空）", nullable = true, example = "")
	public String refund_account_name;

	@Schema(description = "退款银行（付款方，可空）", nullable = true, example = "")
	public String refund_account_bank;

	@Schema(description = "退款账号（付款方，可空）", nullable = true, example = "")
	public String refund_account_no;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer update_time;
}