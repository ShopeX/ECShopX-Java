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
 * 仅 OpenAPI 文档；店铺分账交易统计成功信封（标准 ApiResult，HfpayStatisticsController.distributor）。
 * 证据：data 恒 2 键 totle/list（注意拼写 totle）；**list 恒 {total_count:0,data:[]}**（方法内固定空包装，
 * start_date/end_date/order_id/page/page_size 仅兼容接收不参与查询，@SuppressWarnings("unused")）。
 * totle（{@code HfpayDistributorDayTotalStatisticsService.countTotals}）：distributor_id 缺省/0 → 5 键全 "0.00"；
 * 否则最新店铺日统计（created_at DESC）+ 当日分账后订单指标合成 5 键元字符串（两位小数 HALF_UP）；
 * withdrawal_balance 调汇付 qry001（入驻行 status=3 且 apply_type 1/2、user_cust_id+acct_id 非空，否则 0）。
 */
@Schema(name = "HfpayStatisticsDistributorSuccessEnvelope")
public class HfpayStatisticsDistributorSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计数据（恒 2 键 totle/list；list 恒空包装）")
	public HfpayStatisticsDistributorDataDoc data;

	@Schema(name = "HfpayStatisticsDistributorData")
	public static class HfpayStatisticsDistributorDataDoc {

		@Schema(description = "店铺汇总（5 键元字符串）")
		public HfpayStatisticsDistributorTotleDoc totle;

		@Schema(description = "列表包装（恒 {total_count:0,data:[]}）")
		public HfpayStatisticsDistributorListDoc list;
	}

	@Schema(name = "HfpayStatisticsDistributorTotle", description = "店铺汇总（元字符串，两位小数 HALF_UP；distributor_id 缺省/0 全 \"0.00\"）")
	public static class HfpayStatisticsDistributorTotleDoc {

		@Schema(description = "总计收入（日统计 + 当日分账后净收入 − 退款中）", example = "100.00")
		public String income;

		@Schema(description = "合计退款（日统计 + 当日分账后退款成功）", example = "10.00")
		public String refund;

		@Schema(description = "可提现余额（汇付 qry001；无有效入驻账户 → \"0.00\"）", example = "500.00")
		public String withdrawal_balance;

		@Schema(description = "未结算资金（日统计 + 当日分账后净收入 − 当日已分账本金）", example = "20.00")
		public String unsettled_funds;

		@Schema(description = "已结算资金（日统计 + 当日已分账本金）", example = "80.00")
		public String settlement_funds;
	}

	@Schema(name = "HfpayStatisticsDistributorList", description = "列表包装（本端点恒空）")
	public static class HfpayStatisticsDistributorListDoc {

		@Schema(description = "恒 0", example = "0")
		public Integer total_count;

		@Schema(description = "恒 []（本端点不返回明细行）", example = "[]")
		public List<Object> data;
	}
}