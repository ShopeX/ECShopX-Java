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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；汇付提现记录行（21 键）。
 * 证据：{@code HfpayCashRecordMapper.selectWithdrawListPage}——SELECT a.*（hfpay_cash_record 19 列）+ b.name AS distributor_name
 * （LEFT JOIN distribution_distributor）；{@code HfpayWithdrawRecordListService.getWithdrawList} 逐行富化：
 * login_name（operator_id null/0 → "系统操作"；否则操作员登录名，未命中 → ""）；
 * created_at 原位格式化 "yyyy-MM-dd HH:mm:ss"（LocalDateTime/Timestamp/Date/Instant 按 Asia/Shanghai；字符串原样）；
 * **updated_at 不格式化**（JDBC 原始时间类型）。排序 created_at DESC。
 * cash_status：0 未提交/1 已提交/2 取现成功/3 取现失败；cash_type：T0/T1/D1。
 */
@Schema(name = "HfpayWithdrawGetListRow", description = "提现记录行（19 列 + distributor_name + login_name；created_at 格式化字符串）")
public class HfpayWithdrawGetListRowDoc {

	@Schema(description = "提现记录 ID", example = "1")
	public Long hfpay_cash_record_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（可 null）", example = "1", nullable = true)
	public Long distributor_id;

	@Schema(description = "本地订单号", example = "2026010112000012345")
	public String order_id;

	@Schema(description = "用户 ID（缺省 0）", example = "0")
	public Long user_id;

	@Schema(description = "操作员 ID（缺省 0）", example = "1")
	public Long operator_id;

	@Schema(description = "汇付用户客户号（可 null）", nullable = true)
	public String user_cust_id;

	@Schema(description = "提现金额（分）", example = "10000")
	public Integer trans_amt;

	@Schema(description = "提现方式（T0/T1/D1）", example = "T1")
	public String cash_type;

	@Schema(description = "绑定银行卡 ID（可 null）", nullable = true)
	public String bind_card_id;

	@Schema(description = "实际到账金额（分；可 null）", nullable = true)
	public Integer real_trans_amt;

	@Schema(description = "手续费（分；可 null）", nullable = true)
	public Integer fee_amt;

	@Schema(description = "提现状态（0 未提交/1 已提交/2 取现成功/3 取现失败）", example = "2")
	public Integer cash_status;

	@Schema(description = "汇付响应码（可 null）", nullable = true)
	public String resp_code;

	@Schema(description = "汇付响应描述（可 null）", nullable = true)
	public String resp_desc;

	@Schema(description = "汇付订单号（可 null）", nullable = true)
	public String hf_order_id;

	@Schema(description = "汇付订单日期（可 null）", nullable = true)
	public String hf_order_date;

	@Schema(description = "创建时间（原位格式化 yyyy-MM-dd HH:mm:ss；Asia/Shanghai）", example = "2026-01-01 12:00:00")
	public String created_at;

	@Schema(description = "更新时间（**不格式化**，JDBC 原始时间类型序列化）", nullable = true)
	public Object updated_at;

	@Schema(description = "店铺名（LEFT JOIN；无店铺 null）", nullable = true)
	public String distributor_name;

	@Schema(description = "操作员登录名（富化键：operator_id null/0 → \"系统操作\"；否则登录名，未命中 \"\"）", example = "系统操作")
	public String login_name;
}