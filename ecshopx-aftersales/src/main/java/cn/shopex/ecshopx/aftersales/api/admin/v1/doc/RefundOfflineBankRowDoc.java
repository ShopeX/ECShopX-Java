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
 * 仅 OpenAPI 文档；线下退款银行信息（{@code OfflinePaymentAdminListRowAssembler.toListRowMap}：
 * OfflinePayment 实体 Jackson SNAKE_CASE 全字段 24 键，voucher_pic 覆盖为解析后的数组）。
 * 仅取本公司本订单 check_status=1（已审核）的线下转账支付记录；查无/订单号非数字时外层 data 为 []。
 */
@Schema(name = "RefundOfflineBankRow", description = "已审核线下转账支付记录（24 键；查无时 data 为 []）")
public class RefundOfflineBankRowDoc {

	@Schema(description = "自增 id", example = "1")
	public Long id;

	@Schema(description = "订单号", example = "1001")
	public Long order_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "会员 id", nullable = true, example = "5")
	public Long user_id;

	@Schema(description = "门店 id", nullable = true, example = "0")
	public Long shop_id;

	@Schema(description = "店铺 id（0=平台自营）", nullable = true, example = "0")
	public Long distributor_id;

	@Schema(description = "订单金额（分）", nullable = true, example = "100")
	public Long total_fee;

	@Schema(description = "支付金额（分）", nullable = true, example = "100")
	public Long pay_fee;

	@Schema(description = "审核状态：0 待处理 / 1 已审核 / 2 已拒绝 / 9 已取消（本接口恒 1）", example = "1")
	public Integer check_status;

	@Schema(description = "收款账户 id", nullable = true, example = "1")
	public Long bank_account_id;

	@Schema(description = "收款账户名称", nullable = true, example = "示例商户")
	public String bank_account_name;

	@Schema(description = "收款银行账号", nullable = true, example = "6222000000000000")
	public String bank_account_no;

	@Schema(description = "收款开户银行", nullable = true, example = "中国工商银行")
	public String bank_name;

	@Schema(description = "银联号", nullable = true)
	public String china_ums_no;

	@Schema(description = "付款账户名", nullable = true, example = "张三")
	public String pay_account_name;

	@Schema(description = "付款银行", nullable = true, example = "中国建设银行")
	public String pay_account_bank;

	@Schema(description = "付款账号", nullable = true, example = "6217000000000000")
	public String pay_account_no;

	@Schema(description = "付款流水单号", nullable = true)
	public String pay_sn;

	@Schema(description = "付款凭证图数组（库值 JSON 数组解析；空/非法恒 []）", example = "[]")
	public Object voucher_pic;

	@Schema(description = "转账备注", nullable = true)
	public String transfer_remark;

	@Schema(description = "审核人", nullable = true)
	public String operator_name;

	@Schema(description = "审核备注", nullable = true)
	public String remark;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer update_time;
}
