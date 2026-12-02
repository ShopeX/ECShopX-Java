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
import java.util.List;

/**
 * 仅 OpenAPI 文档；汇付提现记录成功信封（标准 ApiResult，HfpayCashRecordController.getList）。
 * 证据：{@code HfpayWithdrawRecordListService.getWithdrawList}——data 恒 2 键 total/list。
 * total：count（含 cash_status 过滤的计数）；total_amt/finish_total_amt/total_amting/fail_total_amt 为**分**求和
 * （**不带 cash_status 过滤**，仅 company+时间窗+店铺+订单号；finish=status 2、amting=IN(0,1)、fail=status 3；COALESCE 0）。
 * list：{total_count（同 count）, data（行数组，见 HfpayWithdrawGetListRow；created_at DESC；无命中 []）}。
 */
@Schema(name = "HfpayWithdrawGetListSuccessEnvelope")
public class HfpayWithdrawGetListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "记录数据（恒 2 键 total/list）")
	public HfpayWithdrawGetListDataDoc data;

	@Schema(name = "HfpayWithdrawGetListData")
	public static class HfpayWithdrawGetListDataDoc {

		@Schema(description = "金额汇总（分；金额键不带 cash_status 过滤）")
		public HfpayWithdrawGetListTotalDoc total;

		@Schema(description = "分页列表包装")
		public HfpayWithdrawGetListListDoc list;
	}

	@Schema(name = "HfpayWithdrawGetListTotal")
	public static class HfpayWithdrawGetListTotalDoc {

		@Schema(description = "记录数（含 cash_status 过滤）", example = "1")
		public Long count;

		@Schema(description = "提现总额（分；全部状态）", example = "10000")
		public Long total_amt;

		@Schema(description = "成功总额（分；cash_status=2）", example = "8000")
		public Long finish_total_amt;

		@Schema(description = "处理中总额（分；cash_status IN 0,1）", example = "1000")
		public Long total_amting;

		@Schema(description = "失败总额（分；cash_status=3）", example = "1000")
		public Long fail_total_amt;
	}

	@Schema(name = "HfpayWithdrawGetListList")
	public static class HfpayWithdrawGetListListDoc {

		@Schema(description = "总条数（同 total.count）", example = "1")
		public Long total_count;

		@Schema(description = "提现记录行（created_at 倒序；见 HfpayWithdrawGetListRow；无命中 []）")
		public List<HfpayWithdrawGetListRowDoc> data;
	}
}