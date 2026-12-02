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
 * 仅 OpenAPI 文档；汇付提现成功行（{@code HfpayCashRecordRowConverter.columnNamesData(reloaded)} 19 键）。
 * 证据：{@code HfpayCashRecordWithdrawService.withdraw}——insert 后重查返回；新记录 cash_type="T1"、cash_status=0、
 * trans_amt=提现分、order_id 本地生成；real_trans_amt/fee_amt/resp_code/resp_desc/hf_order_id/hf_order_date 初始 null（异步事件后续回填）；
 * created_at/updated_at 格式化 "yyyy-MM-dd HH:mm:ss" 字符串（null 保留，**非嵌套对象**）。
 */
@Schema(name = "HfpayWithdrawRow", description = "提现记录行（19 键；新记录 cash_status=0/cash_type=T1；时间格式化字符串）")
public class HfpayWithdrawRowDoc {

	@Schema(description = "提现记录 ID", example = "1")
	public Long hfpay_cash_record_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID", example = "1")
	public Long distributor_id;

	@Schema(description = "本地订单号（生成器产生）", example = "2026010112000012345")
	public String order_id;

	@Schema(description = "用户 ID（缺省 0）", example = "0")
	public Long user_id;

	@Schema(description = "操作员 ID（JWT，宽松回落 0）", example = "1")
	public Long operator_id;

	@Schema(description = "汇付用户客户号", example = "MC001")
	public String user_cust_id;

	@Schema(description = "提现金额（**分**）", example = "10000")
	public Integer trans_amt;

	@Schema(description = "提现类型（新记录固定 T1）", example = "T1")
	public String cash_type;

	@Schema(description = "绑定银行卡 ID（is_cash=1 卡）", example = "BC001")
	public String bind_card_id;

	@Schema(description = "实际到账金额（分；新记录 null，异步回填）", nullable = true)
	public Integer real_trans_amt;

	@Schema(description = "手续费（分；新记录 null，异步回填）", nullable = true)
	public Integer fee_amt;

	@Schema(description = "提现状态（新记录 0 处理中；异步事件后续更新）", example = "0")
	public Integer cash_status;

	@Schema(description = "汇付响应码（新记录 null）", nullable = true)
	public String resp_code;

	@Schema(description = "汇付响应描述（新记录 null）", nullable = true)
	public String resp_desc;

	@Schema(description = "汇付订单号（新记录 null）", nullable = true)
	public String hf_order_id;

	@Schema(description = "汇付订单日期（新记录 null）", nullable = true)
	public String hf_order_date;

	@Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss；null 保留）", example = "2026-01-01 12:00:00", nullable = true)
	public String created_at;

	@Schema(description = "更新时间（yyyy-MM-dd HH:mm:ss；null 保留）", example = "2026-01-01 12:00:00", nullable = true)
	public String updated_at;
}