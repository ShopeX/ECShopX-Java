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
 * 仅 OpenAPI 文档；B级业绩成功信封（标准 ApiResult，popularize front BrokerageController.getSecondBrokerageList →
 * PopularizeH5SecondBrokerageReadService.getSecondBrokerageList）。
 *
 * <p>证据：**两段归属不同会员**——已结算段取 {@code promoter_user_id}（目标推广员），
 * 未结算段取 {@code claims.user_id}（当前登录会员）；两段都用同一 page/pageSize/brokerage_source。
 * 外层按 close_type：
 * <ul>
 *   <li>close → data 直接是已结算段 {total_count,list}</li>
 *   <li>noClose → data 直接是未结算段</li>
 *   <li>其余（含缺省）→ data = {close, noClose, info}（**两段始终都查询**）</li>
 * </ul>
 *
 * <p>info 恒 8 键（{@code PopularizeH5BrokerageCountReadService.getPromoterBrokerageInfo}，按目标推广员统计）：
 * promoter_mobile 为**解密后明文、不脱敏**（无联系人/空白 → null）；其余 7 键为整数（金额单位分），
 * hasbeenCashWithdrawalRebate = rebateTotal − cashWithdrawalRebate − freezeCashWithdrawalRebate − noCloseRebate（可为负）。
 *
 * <p>段内行结构复用 {@link PopularizeFrontBrokerageListSuccessEnvelopeDoc.PopularizeFrontBrokerageRowDoc}（17 基础键 + 5 条件富化键，买家资料脱敏）。
 * 副作用：无（只读 SELECT + 敏感字段解密）。
 */
@Schema(
		name = "PopularizeFrontSecondBrokerageListSuccessEnvelope",
		description = "B级业绩成功信封（data：{close,noClose,info} 或单段 {total_count,list}）")
public class PopularizeFrontSecondBrokerageListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"结果两形态（互斥）：① 缺省/其他 close_type → {close,noClose,info}；"
							+ "② close_type=close|noClose → 直接为对应单段 {total_count,list}。"
							+ "完整样例见本操作 200 响应的 examples",
			oneOf = {
				PopularizeFrontSecondBrokerageBothDoc.class,
				PopularizeFrontBrokerageListSuccessEnvelopeDoc.PopularizeFrontBrokerageSegmentDoc.class
			})
	public Object data;

	/** 形态①：{@code data.put("close"/"noClose"/"info", ...)}。 */
	@Schema(name = "PopularizeFrontSecondBrokerageBoth", description = "双段 + 推广员汇总（close_type 非 close/noClose 时）")
	public static class PopularizeFrontSecondBrokerageBothDoc {

		@Schema(description = "已结算段（is_close=true；**归属 promoter_user_id**）")
		public PopularizeFrontBrokerageListSuccessEnvelopeDoc.PopularizeFrontBrokerageSegmentDoc close;

		@Schema(description = "未结算段（is_close=false；**归属当前登录会员 claims.user_id**）")
		public PopularizeFrontBrokerageListSuccessEnvelopeDoc.PopularizeFrontBrokerageSegmentDoc noClose;

		@Schema(description = "目标推广员汇总（恒 8 键）")
		public PopularizeFrontSecondBrokerageInfoDoc info;
	}

	/** info 8 键。证据：{@code getPromoterBrokerageInfo}。 */
	@Schema(name = "PopularizeFrontSecondBrokerageInfo", description = "推广员佣金汇总（8 键，金额单位分）")
	public static class PopularizeFrontSecondBrokerageInfoDoc {

		@Schema(
				description = "推广员手机号（**解密后明文，本端不脱敏**；无联系人记录或空白 → null）",
				example = "13800000000")
		public String promoter_mobile;

		@Schema(description = "分销商品总金额（分；统计表 item_total_price，无行/null → 0）", example = "19900")
		public Integer itemTotalPrice;

		@Schema(description = "分销佣金总金额（分；统计表 rebate_total）", example = "2000")
		public Integer rebateTotal;

		@Schema(description = "可提现佣金（分；统计表 cash_withdrawal_rebate）", example = "1500")
		public Integer cashWithdrawalRebate;

		@Schema(description = "申请提现冻结佣金（分；统计表 freeze_cash_withdrawal_rebate）", example = "0")
		public Integer freezeCashWithdrawalRebate;

		@Schema(
				description =
						"已提现佣金（分；**计算值** rebateTotal − cashWithdrawalRebate − freezeCashWithdrawalRebate − noCloseRebate，"
								+ "**可为负数**，非统计表 payed_rebate 列）",
				example = "0")
		public Integer hasbeenCashWithdrawalRebate;

		@Schema(description = "未结算佣金（分；统计表 no_close_rebate）", example = "500")
		public Integer noCloseRebate;

		@Schema(description = "分销佣金总积分（统计表 point_total）", example = "0")
		public Integer pointTotal;
	}
}