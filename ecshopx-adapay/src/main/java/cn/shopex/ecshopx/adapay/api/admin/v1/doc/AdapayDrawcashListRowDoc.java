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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；提现记录行，对应 {@code AdapayDrawCashWithdrawService.getList}
 * 行组装（12 固定键；null 字符串回退空串）。
 */
@Schema(name = "AdapayDrawcashListRow", description = "提现记录行（12 键）")
public class AdapayDrawcashListRowDoc {

	@Schema(description = "提现记录 id（adapay_draw_cash.id）", example = "1")
	public Long id;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(
			description = "提现订单号（发起时格式 CS_yyyyMMddHHmmss+6位随机；null → 空串）",
			example = "CS_20231127120000123456")
	public String order_no;

	@Schema(description = "取现类型：T1-T+1；D1-D+1；D0-即时（null → 空串）", example = "D0")
	public String cash_type;

	@Schema(description = "取现金额（人民币分，字符串；null → 空串）", example = "100")
	public String cash_amt;

	@Schema(description = "提现状态：succeeded / failed / pending（null → 空串）", example = "succeeded")
	public String status;

	@Schema(description = "备注；status 为 succeeded/pending 时强制空串", example = "")
	public String remark;

	@Schema(description = "提现银行卡号（null → 空串；DataPass 屏蔽态脱敏）", example = "622200")
	public String bank_card;

	@Schema(description = "银行卡户名（null → 空串）", example = "示例科技有限公司")
	public String user_name;

	@Schema(description = "汇付开户会员 id（字符串，主商户为 \"0\"；null → 空串）", example = "0")
	public String adapay_member_id;

	@Schema(description = "操作者 id（null → 0）", example = "1")
	public Integer operator_id;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;
}