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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；推广员首页成功信封（标准 ApiResult，popularize front PromoterController.indexCount →
 * PromoterFrontIndexCountService.indexCount）。
 *
 * <p>证据：data 恒 **12 键**（**snake_case 与 camelCase 混用**），LinkedHashMap 插入序即下列声明序；
 * **全部为整数**（long 经 toBoundedInt 截断到 [0, Integer.MAX_VALUE]）。金额单位**分**，积分单位为积分。
 *
 * <p>数据来源：
 * <ul>
 *   <li>promoter_order_count / promoter_grade_order_count = {@code popularize_brokerage} 计数，
 *       company_id+user_id+source=order|order_team 且 **price&gt;0**</li>
 *   <li>itemTotalPrice / cashWithdrawalRebate / noCloseRebate / rebateTotal /
 *       freezeCashWithdrawalRebate / pointTotal 取 {@code popularize_brokerage_statistics} 单行
 *       （无行或列 null → 0）</li>
 *   <li>taskBrokerageItemTotalFee = {@code popularize_task_brokerage_count} 的 SUM(rebate_money)</li>
 *   <li>**taskBrokerageItemTotalPoint 服务写死 0**</li>
 *   <li>isbuy_promoter / notbuy_promoter = 关系树 **2 层 BFS** 下级计数（is_buy=1 / 0），
 *       与 /promoter/children 同源（含 disabled=0 与非活跃会员剔除）</li>
 * </ul>
 *
 * <p>前置：本人无推广员行 → 嵌入 422「当前用户不是推广员」。副作用：无（只读 SELECT）。
 */
@Schema(
		name = "PopularizeFrontPromoterIndexSuccessEnvelope",
		description = "推广员首页成功信封（data 恒 12 键，全部整数）")
public class PopularizeFrontPromoterIndexSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "首页统计（恒 12 键）")
	public PopularizeFrontPromoterIndexDataDoc data;

	@Schema(name = "PopularizeFrontPromoterIndexData")
	public static class PopularizeFrontPromoterIndexDataDoc {

		@Schema(description = "本人订单佣金笔数（source=order 且 price>0；上限 Integer.MAX_VALUE）", example = "3")
		public Integer promoter_order_count;

		@Schema(description = "团队订单佣金笔数（source=order_team 且 price>0）", example = "1")
		public Integer promoter_grade_order_count;

		@Schema(description = "分销商品总金额（分；统计表 item_total_price，无行/null → 0）", example = "19900")
		public Integer itemTotalPrice;

		@Schema(description = "可提现佣金（分；统计表 cash_withdrawal_rebate）", example = "1500")
		public Integer cashWithdrawalRebate;

		@Schema(description = "未结算佣金（分；统计表 no_close_rebate）", example = "500")
		public Integer noCloseRebate;

		@Schema(description = "分销佣金总金额（分；统计表 rebate_total）", example = "2000")
		public Integer rebateTotal;

		@Schema(description = "申请提现冻结佣金（分；统计表 freeze_cash_withdrawal_rebate）", example = "0")
		public Integer freezeCashWithdrawalRebate;

		@Schema(description = "任务制返佣奖金合计（分；task_brokerage_count SUM(rebate_money)）", example = "0")
		public Integer taskBrokerageItemTotalFee;

		@Schema(description = "**服务写死 0**（不读任何列）", example = "0")
		public Integer taskBrokerageItemTotalPoint;

		@Schema(description = "已购下级人数（2 层 BFS 关系树，is_buy=1）", example = "1")
		public Integer isbuy_promoter;

		@Schema(description = "未购下级人数（2 层 BFS 关系树，is_buy=0）", example = "2")
		public Integer notbuy_promoter;

		@Schema(description = "分销佣金总积分（统计表 point_total）", example = "0")
		public Integer pointTotal;
	}
}