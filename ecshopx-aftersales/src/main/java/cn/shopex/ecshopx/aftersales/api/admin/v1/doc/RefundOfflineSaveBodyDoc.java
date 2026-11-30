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
 * 仅 OpenAPI 文档；线下退款请求体（{@code AftersalesOfflineRefundSaveService.saveOfflineRefund} 消费的 7 键，
 * 全部必填：null/空白报错）。JSON body 与 query/form 双通道合并（body 优先）。company_id 取自 Operator JWT。
 * 注意校验文案与字段语义存在错位（refund_bn 文案为「售后单号必填」；refund_account_bank/no 文案互换），按代码原样记录。
 */
@Schema(name = "RefundOfflineSaveBody", description = "线下退款入参（7 键全必填；query/form 与 JSON body 合并，body 优先）")
public class RefundOfflineSaveBodyDoc {

	@Schema(
			description = "退款单号（必填整数；缺失/空白/非整数报「售后单号必填」——文案沿用售后口径；查无报「未查询到退款单」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "202311270000001")
	public Object refund_bn;

	@Schema(description = "收款人户名（必填；缺失报「收款人户名必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
	public String bank_account_name;

	@Schema(description = "收款银行帐号（必填；缺失报「收款银行帐号必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "6222000000000000")
	public String bank_account_no;

	@Schema(description = "收款开户银行（必填；缺失报「开户银行必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "中国工商银行")
	public String bank_name;

	@Schema(description = "退款人户名（付款方，必填；缺失报「退款人户名必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "示例商户")
	public String refund_account_name;

	@Schema(
			description = "退款银行（付款方开户行，必填；缺失报「退款银行帐号必填」——文案与字段错位，按代码原样）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "中国建设银行")
	public String refund_account_bank;

	@Schema(
			description = "退款账号（付款方账号，必填；缺失报「退款开户银行必填」——文案与字段错位，按代码原样）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "6217000000000000")
	public String refund_account_no;
}