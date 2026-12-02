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
 * 仅 OpenAPI 文档；平台分账交易统计成功信封（标准 ApiResult，HfpayStatisticsController.company）。
 * 证据：{@code HfpayCompanyStatisticsFacadeService.getCompanyStatistics}——data 恒 2 键 totle/list（注意拼写 totle）。
 * totle（{@code HfpayCompanyDayTotalStatisticsService.countType2}）：5 键**元字符串**（两位小数 HALF_UP）——
 * 最新 type=2 日统计 + 当日订单指标合成；withdrawal_balance 调汇付 qry001（配置缺失/异常被捕获 → "0.00"）。
 * list：{total_count（入驻行数，apply_type IN 1/2 且 status=3；空页 → 0）, data（店铺行数组，见 HfpayStatisticsCompanyRow）}。
 */
@Schema(name = "HfpayStatisticsCompanySuccessEnvelope")
public class HfpayStatisticsCompanySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计数据（恒 2 键 totle/list）")
	public HfpayStatisticsCompanyDataDoc data;

	@Schema(name = "HfpayStatisticsCompanyData")
	public static class HfpayStatisticsCompanyDataDoc {

		@Schema(description = "平台汇总（5 键元字符串）")
		public HfpayStatisticsCompanyTotleDoc totle;

		@Schema(description = "店铺列表包装")
		public HfpayStatisticsCompanyListDoc list;
	}

	@Schema(name = "HfpayStatisticsCompanyTotle", description = "平台汇总（元字符串，两位小数 HALF_UP）")
	public static class HfpayStatisticsCompanyTotleDoc {

		@Schema(description = "总计收入（日统计 + 当日收入手续费）", example = "100.00")
		public String income;

		@Schema(description = "合计退款（日统计 + 当日退款手续费）", example = "10.00")
		public String refund;

		@Schema(description = "可提现余额（汇付 qry001；配置缺失/异常 → \"0.00\"）", example = "500.00")
		public String withdrawal_balance;

		@Schema(description = "未结算资金（日统计 + 当日净额 − 当日已分账本金）", example = "20.00")
		public String unsettled_funds;

		@Schema(description = "已结算资金（日统计 + 当日已分账本金）", example = "80.00")
		public String settlement_funds;
	}

	@Schema(name = "HfpayStatisticsCompanyList")
	public static class HfpayStatisticsCompanyListDoc {

		@Schema(description = "总条数（Long；入驻行 apply_type IN 1/2 且 status=3；空页 → 0）", example = "1")
		public Long total_count;

		@Schema(description = "店铺统计行（见 HfpayStatisticsCompanyRow；无命中 []）")
		public List<HfpayStatisticsCompanyRowDoc> data;
	}
}