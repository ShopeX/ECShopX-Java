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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；团购订单详情成功信封，对应 {@code CommunityAdminOrderDetailService.getDetail}：
 * data 8 键：orderInfo/tradeInfo/tradeList/cancelData/afterSaleInfo（bundle 5）
 * + distributor/community_activity(恒 null)/profit（社区 3）。
 */
@Schema(name = "CommunityOrderDetailSuccessEnvelope")
public class CommunityOrderDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "订单详情（8 键）")
	public CommunityOrderDetailDataDoc data;

	@Schema(name = "CommunityOrderDetailData")
	public static class CommunityOrderDetailDataDoc {

		@Schema(description = "订单信息（159 键上限，见 CommunityOrderDetailOrderInfo）")
		public CommunityOrderDetailOrderInfoDoc orderInfo;

		@Schema(description = "最新交易（50 键，见 CommunityOrderTradeRow；time_expire/time_start 倒序首条；无交易 {}）")
		public CommunityOrderTradeRowDoc tradeInfo;

		@ArraySchema(
				schema = @Schema(implementation = CommunityOrderTradeRowDoc.class),
				arraySchema = @Schema(description = "支付成功交易列表（trade_state=SUCCESS 子集；无 []）"))
		public List<CommunityOrderTradeRowDoc> tradeList;

		@Schema(description = "取消申请（cancel_status 非 NO_APPLY 且存在行时 9 键：cancel_id/order_id/company_id/"
				+ "cancel_from/cancel_reason/refund_status/progress/create_time/update_time；否则 {}）",
				example = "{}")
		public Object cancelData;

		@Schema(description = "售后列表（本接口 checkaftersales=false 恒 []）", example = "[]")
		public List<Object> afterSaleInfo;

		@Schema(description = "店铺信息（=orderInfo.distributor_info 同一对象，75 键）")
		public CommunityOrderDistributorInfoDoc distributor;

		@Schema(description = "团购活动（本接口恒 null）", nullable = true)
		public Object community_activity;

		@Schema(description = "分润信息（**数组**：无 order_profit 行 []；有则单元素 30 键：27 分润列 + "
				+ "distributor_info（分润店铺 73 键或 {}）+ seller_info/popularize_seller_info"
				+ "（导购 5 键 salesperson_id/name/mobile/number/shop_name 或 {}））",
				example = "[]")
		public List<Object> profit;
	}
}