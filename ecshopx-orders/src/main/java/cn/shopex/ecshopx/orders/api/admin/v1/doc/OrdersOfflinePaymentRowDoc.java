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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；线下转账单行（审核后重查 selectById，SNAKE_CASE ObjectMapper convertValue，
 * OfflinePaymentDoCheckService.doCheck:204-205）。恒 24 键 = OfflinePayment 域全部字段（默认 inclusion ALWAYS，null 键也输出）。
 */
@Schema(name = "OrdersOfflinePaymentRow", description = "线下转账单（恒 24 键，域字段 snake_case 全量）")
public class OrdersOfflinePaymentRowDoc {

	@Schema(description = "自增 ID", example = "1")
	public Long id;

	@Schema(description = "订单号", example = "202311010001")
	public Long order_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "门店 ID（缺省 0）", example = "0")
	public Long shop_id;

	@Schema(description = "分销商 ID（缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "订单金额（分）", example = "9900")
	public Long total_fee;

	@Schema(description = "支付金额（分；通过时覆写为入参 pay_fee HALF_UP 取整）", example = "9900")
	public Long pay_fee;

	@Schema(description = "审核状态：0 待处理 / 1 已审核 / 2 已拒绝 / 9 已取消（本端点成功后为 1 或 2）", example = "1")
	public Integer check_status;

	@Schema(description = "收款账户 ID", example = "1")
	public Long bank_account_id;

	@Schema(description = "收款账户名称（取收款账户行）", example = "示例公司")
	public String bank_account_name;

	@Schema(description = "银行账号（取收款账户行）", example = "6222020200112233445")
	public String bank_account_no;

	@Schema(description = "开户银行（取收款账户行）", example = "招商银行上海分行")
	public String bank_name;

	@Schema(description = "银联号（取收款账户行；可 null）", example = "102290000000")
	public String china_ums_no;

	@Schema(description = "付款账户名（可 null）", example = "张三")
	public String pay_account_name;

	@Schema(description = "付款银行（可 null）", example = "招商银行")
	public String pay_account_bank;

	@Schema(description = "付款账号（可 null）", example = "6222020200112233445")
	public String pay_account_no;

	@Schema(description = "付款流水单号（可 null）", example = "20231101123456")
	public String pay_sn;

	@Schema(description = "付款凭证图片（JSON 数组字符串；可 null）", example = "[\"https://cdn.example.com/voucher.jpg\"]")
	public String voucher_pic;

	@Schema(description = "转账备注（可 null）", example = "货款")
	public String transfer_remark;

	@Schema(description = "审核人（取 Operator JWT mobile；可 null）", example = "13800000000")
	public String operator_name;

	@Schema(description = "审核备注（拒绝时为截断 500 码点的入参 remark；可 null）", example = "凭证不清晰")
	public String remark;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒；可 null）", example = "1700000000")
	public Integer update_time;
}