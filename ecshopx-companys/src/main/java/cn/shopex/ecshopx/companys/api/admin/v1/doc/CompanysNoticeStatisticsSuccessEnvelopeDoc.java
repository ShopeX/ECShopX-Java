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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取商城总量统计成功信封，对应
 * {@code ApiResult.ok(CompanysNoticeStatisticsService.getOrderStatusCount(companyId))}：
 * data 恒 7 键（fillAdminNoticeCounts；计数超 int 截断为 Integer.MAX_VALUE）。
 */
@Schema(name = "CompanysNoticeStatisticsSuccessEnvelope")
public class CompanysNoticeStatisticsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "商城总量统计（7 键）")
	public CompanysNoticeStatisticsDataDoc data;

	@Schema(name = "CompanysNoticeStatisticsData")
	public static class CompanysNoticeStatisticsDataDoc {

		@Schema(description = "待发货订单数（countWaitDeliveryOrders；超 int 截断）", example = "12")
		public Integer wait_delivery_count;

		@Schema(
				description = "库存预警文案（i18n companys.notice.warning_goods_count，缺省「{plat} (自营) / {all} (全部)  」；"
						+ "预警阈值取平台 warning store 配置）",
				example = "3 (自营) / 8 (全部)  ")
		public String warning_goods_count;

		@Schema(description = "自营低库存商品数（countLowStockItemsPlat）", example = "3")
		public Integer warning_goods_count_plat;

		@Schema(description = "进行中的秒杀活动数（countActiveSeckill，当前秒）", example = "2")
		public Integer started_seckill_count;

		@Schema(description = "进行中的拼团活动数（countActiveGroups；**键名拼写 gtoups**）", example = "1")
		public Integer started_gtoups_count;

		@Schema(description = "待处理售后数（countAftersalesPending）", example = "4")
		public Integer aftersales_count;

		@Schema(description = "未重提交的退款异常日志数（countRefundErrorLogsNotResubmit）", example = "0")
		public Integer refund_errorlogs_count;
	}
}