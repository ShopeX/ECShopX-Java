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
 * 仅 OpenAPI 文档；佣金统计成功信封（标准 ApiResult，popularize front BrokerageController.brokerageCount →
 * PopularizeH5BrokerageCountReadService.brokerageCount → brokerageCountPromoterBranch）。
 *
 * <p>证据：{@code brokerageCount(companyId, userId, distributorIdRaw)} **忽略 distributorIdRaw**，
 * 直接走推广员分支；data 恒 14 键（**camelCase，仅 limit_time 为 snake_case**），LinkedHashMap 插入序即下列声明序。
 *
 * <p>数据来源：
 * <ul>
 *   <li>前 6 键取自 {@code popularize_brokerage_statistics}（company_id+user_id 单行；无行或列 null → 0），
 *       {@code (int) longOrZero(...)} 窄化为 int</li>
 *   <li>taskBrokerageItemTotalFee = {@code popularize_task_brokerage_count} 的
 *       {@code COALESCE(SUM(rebate_money),0)}（company_id+user_id）</li>
 *   <li>order 与 orderTeam 系列 6 键 = {@code popularize_brokerage} 的 {@code COALESCE(SUM(rebate),0)}，
 *       固定 {@code commission_type='money'}，按 {@code source='order'|'order_team'} ×
 *       {@code is_close=false|true} 四次聚合；*Rebate 合计为两分支相加（**int 相加，可能溢出**）</li>
 *   <li>limit_time 取自 Redis {@code popularizeConfig:{companyId}} 合并配置（缺省 0；
 *       写入端原样保存，**类型随配置而定**）</li>
 * </ul>
 *
 * <p>金额单位为**分**（{@code popularize_brokerage.rebate} 列注释）。副作用：无（只读 SELECT + Redis GET）。
 */
@Schema(
		name = "PopularizeFrontBrokerageCountSuccessEnvelope",
		description = "佣金统计成功信封（data 恒 14 键，金额单位分）")
public class PopularizeFrontBrokerageCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "佣金统计（恒 14 键）")
	public PopularizeFrontBrokerageCountDataDoc data;

	@Schema(name = "PopularizeFrontBrokerageCountData")
	public static class PopularizeFrontBrokerageCountDataDoc {

		@Schema(description = "已提现佣金（分；统计表 payed_rebate，无行/null → 0）", example = "0")
		public Integer payedRebate;

		@Schema(description = "分销商品总金额（分；统计表 item_total_price）", example = "19900")
		public Integer itemTotalPrice;

		@Schema(description = "可提现佣金（分；统计表 cash_withdrawal_rebate）", example = "1500")
		public Integer cashWithdrawalRebate;

		@Schema(description = "未结算佣金（分；统计表 no_close_rebate）", example = "500")
		public Integer noCloseRebate;

		@Schema(description = "分销佣金总金额（分；统计表 rebate_total）", example = "2000")
		public Integer rebateTotal;

		@Schema(description = "申请提现冻结佣金（分；统计表 freeze_cash_withdrawal_rebate）", example = "0")
		public Integer freezeCashWithdrawalRebate;

		@Schema(
				description = "任务制返佣奖金合计（分；task_brokerage_count SUM(rebate_money)，无行 → 0）",
				example = "0")
		public Integer taskBrokerageItemTotalFee;

		@Schema(
				description = "订单佣金未结算部分（分；brokerage SUM(rebate)，commission_type=money、source=order、is_close=false）",
				example = "300")
		public Integer orderNoCloseRebate;

		@Schema(description = "订单佣金已结算部分（分；同上 is_close=true）", example = "1200")
		public Integer orderCloseRebate;

		@Schema(description = "订单佣金合计（分；orderNoCloseRebate + orderCloseRebate，int 相加）", example = "1500")
		public Integer orderRebate;

		@Schema(
				description = "团队订单佣金未结算部分（分；source=order_team、is_close=false）",
				example = "200")
		public Integer orderTeamNoCloseRebate;

		@Schema(description = "团队订单佣金已结算部分（分；source=order_team、is_close=true）", example = "300")
		public Integer orderTeamCloseRebate;

		@Schema(
				description = "团队订单佣金合计（分；orderTeamNoCloseRebate + orderTeamCloseRebate，int 相加）",
				example = "500")
		public Integer orderTeamRebate;

		@Schema(
				description =
						"结算等待天数（推广配置 limit_time；**唯一的 snake_case 键**；缺省整数 0，"
								+ "配置端原样保存故可能为字符串；配置对象为 null 时该键值为 null）",
				example = "0")
		public Object limit_time;
	}
}