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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；佣金提现列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * CashWithdrawalController:119）。data 恒 2 键 list + total_count（**Integer**）
 * （{@code CashWithdrawalListCoreService.buildList}:52-136，created 倒序）。
 * 行恒 16 键（toRow:138-155 的 14 键 + alipay_name/alipay_account 按 user_id 关联 PromoterAlipay 回填，缺省 ""）。
 * merchant operator_type 按名下门店 distributor_id 集合过滤（空 → 空结果）。
 */
@Schema(name = "DistributionCashWithdrawalListSuccessEnvelope")
public class DistributionCashWithdrawalListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public DistributionCashWithdrawalListDataDoc data;

	@Schema(name = "DistributionCashWithdrawalListData")
	public static class DistributionCashWithdrawalListDataDoc {

		@Schema(description = "提现行（created 倒序；行恒 16 键）")
		public List<DistributionCashWithdrawalListRowDoc> list;

		@Schema(description = "总条数（**Integer**）", example = "1")
		public Integer total_count;
	}

	@Schema(name = "DistributionCashWithdrawalListRow", description = "提现行（恒 16 键）")
	public static class DistributionCashWithdrawalListRowDoc {

		@Schema(description = "提现申请 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "分销员 id（String）", example = "1")
		public String distributor_id;

		@Schema(description = "分销员名（可 null）")
		public String distributor_name;

		@Schema(description = "openId（可 null）")
		public String open_id;

		@Schema(description = "用户 id（可 null）", example = "1")
		public String user_id;

		@Schema(description = "分销员手机号（可 null）", example = "13800000000")
		public String distributor_mobile;

		@Schema(description = "金额（分，Integer，缺省 0）", example = "10000")
		public Integer money;

		@Schema(description = "状态（apply/process/success/reject/cancel）", example = "apply")
		public String status;

		@Schema(description = "备注（可 null）")
		public String remarks;

		@Schema(description = "小程序 appid（可 null）")
		public String wxa_appid;

		@Schema(description = "门店 id（缺省 0）", example = "0")
		public Long shop_id;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000")
		public Long created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Long updated;

		@Schema(description = "支付宝姓名（按 user_id 关联回填，缺省 \"\"）")
		public String alipay_name;

		@Schema(description = "支付宝账号（按 user_id 关联回填，缺省 \"\"）")
		public String alipay_account;
	}
}