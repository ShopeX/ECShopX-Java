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

/**
 * 仅 OpenAPI 文档；获取佣金统计成功信封（**标准 ApiResult**，BrokerageController.brokerageCount:214）。
 * data 恒 8 键（PopularizeBrokerageCountReadService.brokerageCount:50-107）：
 * 7 个 Long 统计键（payedRebate/itemTotalPrice/cashWithdrawalRebate/noCloseRebate/rebateTotal/
 * freezeCashWithdrawalRebate/pointTotal，恒 longOrZero）+ countDataShop（恒 3 键：
 * rebate_sum_noclose=noCloseRebate/price_sum=itemTotalPrice/rebate_sum=rebateTotal）。
 * user_id>0 → 单推广员统计行（promoter_brokerage_statistics）；否则公司 SUM。
 * **distributor_id 仅做格式校验（^\d+$），>0 也不参与过滤**。查无全 0。
 * 副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="popularize.brokerage.count")。
 */
@Schema(name = "PopularizeBrokerageCountSuccessEnvelope")
public class PopularizeBrokerageCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "佣金统计（恒 8 键）")
	public PopularizeBrokerageCountDataDoc data;

	@Schema(name = "PopularizeBrokerageCountData")
	public static class PopularizeBrokerageCountDataDoc {

		@Schema(description = "已支付佣金（分；Long，查无 0）", example = "1000")
		public Long payedRebate;

		@Schema(description = "订单商品总额（分；Long）", example = "99000")
		public Long itemTotalPrice;

		@Schema(description = "已提现佣金（分；Long）", example = "500")
		public Long cashWithdrawalRebate;

		@Schema(description = "未结算佣金（分；Long）", example = "300")
		public Long noCloseRebate;

		@Schema(description = "佣金总额（分；Long）", example = "1800")
		public Long rebateTotal;

		@Schema(description = "提现冻结佣金（分；Long）", example = "200")
		public Long freezeCashWithdrawalRebate;

		@Schema(description = "积分佣金总额（Long）", example = "0")
		public Long pointTotal;

		@Schema(description = "店铺维度统计（恒 3 键，值复制自上级同名统计）")
		public PopularizeBrokerageCountShopDoc countDataShop;
	}

	@Schema(name = "PopularizeBrokerageCountShop", description = "店铺维度统计（恒 3 键）")
	public static class PopularizeBrokerageCountShopDoc {

		@Schema(description = "未结算佣金（分；=noCloseRebate）", example = "300")
		public Long rebate_sum_noclose;

		@Schema(description = "订单商品总额（分；=itemTotalPrice）", example = "99000")
		public Long price_sum;

		@Schema(description = "佣金总额（分；=rebateTotal）", example = "1800")
		public Long rebate_sum;
	}
}