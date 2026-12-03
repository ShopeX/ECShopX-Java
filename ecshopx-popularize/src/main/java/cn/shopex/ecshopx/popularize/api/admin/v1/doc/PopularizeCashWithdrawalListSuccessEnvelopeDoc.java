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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取佣金提现列表成功信封（**标准 ApiResult**，BrokerageController.getCashWithdrawalList:151）。
 * data 恒 3 键 total_count（Long）/list（行恒 14 键）/count（恒 4 键统计：apply=Σmoney(status=apply)/
 * success=Σmoney(status=success)/userCount=COUNT(DISTINCT user_id)/all=Σrebate(brokerage is_close=true)，均 Long COALESCE 0，
 * **count 不受 mobile/status 过滤影响**）。
 * 过滤：company_id + mobile（非空白 → **加密后精确匹配**）+ status（非空白 trim 精确）；created DESC。
 * page/pageSize 必填（pageSize **1-100**）。DataPass 属性真值 → mobile 掩码（前3+******+第10位起）。
 * 副作用：无（只读 + 4 聚合查询）；GET 不触发 @ShopLog。@Activated(routeAlias="popularize.cash_withdrawals.list.get")。
 */
@Schema(name = "PopularizeCashWithdrawalListSuccessEnvelope")
public class PopularizeCashWithdrawalListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 3 键）")
	public PopularizeCashWithdrawalListDataDoc data;

	@Schema(name = "PopularizeCashWithdrawalListData")
	public static class PopularizeCashWithdrawalListDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "提现申请行数组（每行恒 14 键；无数据 []）")
		public List<PopularizeCashWithdrawalRowDoc> list;

		@Schema(description = "全局统计（恒 4 键；不受列表过滤影响）")
		public PopularizeCashWithdrawalCountDoc count;
	}

	@Schema(name = "PopularizeCashWithdrawalCount", description = "提现统计（恒 4 键）")
	public static class PopularizeCashWithdrawalCountDoc {

		@Schema(description = "待处理提现金额合计（分；Long；status=apply）", example = "1000")
		public Long apply;

		@Schema(description = "已成功提现金额合计（分；Long；status=success）", example = "5000")
		public Long success;

		@Schema(description = "提现推广员数（Long；COUNT DISTINCT user_id）", example = "3")
		public Long userCount;

		@Schema(description = "已结算佣金总额（分；Long；brokerage is_close=true Σrebate）", example = "9000")
		public Long all;
	}
}