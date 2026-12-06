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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 订单数量成功信封（标准 ApiResult，front WxappOrderController.countOrders）。
 * 证据：WxappOrderCountOrdersService.countOrders ——
 * **data 键集随 order_type 变化**（键缺省 → service）：
 * service/bargain → 3 键 {service_notpay,service_payed,rate_status}（order_associations NOTPAY/DONE 计数）；
 * normal → **10 键**（normal_notpay_notdelivery/normal_payed_notdelivery/normal_payed_daifahuo/normal_payed_daishouhuo/
 * normal_payed_daiziti/normal_not_rate + aftersales_pending/aftersales_processing/aftersales + rate_status）；
 * 其余值 → **1 键 {rate_status}**。
 * **user_id falsy → data={} 空对象**（ApiResult NON_NULL 下 data 为空 Map）。
 * is_distribution truthy → 按 claims.mobile 解析 distributor_id，计数改按店铺维度；否则本人维度。
 * 副作用：无（只读 SELECT 计数 + Redis 读评价开关）。
 */
@Schema(name = "OrdersFrontOrdersCountTabsSuccessEnvelope")
public class OrdersFrontOrdersCountTabsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计结果（normal 10 键全集建模；service/bargain 仅 service_* 2 键+rate_status；其余仅 rate_status）")
	public OrdersFrontOrdersCountTabsDataDoc data;

	@Schema(name = "OrdersFrontOrdersCountTabsData")
	public static class OrdersFrontOrdersCountTabsDataDoc {

		@Schema(description = "服务/砍价单待付款数（**仅 order_type=service/bargain**；order_associations NOTPAY）", example = "1")
		public Long service_notpay;

		@Schema(description = "服务/砍价单已完成数（**仅 order_type=service/bargain**；order_associations DONE）", example = "2")
		public Long service_payed;

		@Schema(description = "待付款数（**仅 normal**；NOTPAY）", example = "1")
		public Long normal_notpay_notdelivery;

		@Schema(description = "已付款未发货数（**仅 normal**；PAYED/WAIT_BUYER_CONFIRM + NOTZITI）", example = "2")
		public Long normal_payed_notdelivery;

		@Schema(description = "待发货数（**仅 normal**；PAYED + NOTZITI）", example = "1")
		public Long normal_payed_daifahuo;

		@Schema(description = "待收货数（**仅 normal**；WAIT_BUYER_CONFIRM + delivery DONE + NOTZITI，与列表 status=1 一致）", example = "1")
		public Long normal_payed_daishouhuo;

		@Schema(description = "待自提数（**仅 normal**；PAYED + ziti PENDING；分销模式加 is_distribution 条件）", example = "0")
		public Long normal_payed_daiziti;

		@Schema(description = "待评价数（**仅 normal**；DONE + is_rate=0）", example = "3")
		public Long normal_not_rate;

		@Schema(description = "售后待处理数（**仅 normal**；aftersales_status=0，本人维度）", example = "0")
		public Long aftersales_pending;

		@Schema(description = "售后处理中数（**仅 normal**；aftersales_status=1，本人维度）", example = "1")
		public Long aftersales_processing;

		@Schema(description = "售后合计（**仅 normal**；status 0/1，本人维度）", example = "1")
		public Long aftersales;

		@Schema(description = "租户评价开关（恒输出；Redis rate_status 非 true → false）", example = "true")
		public Boolean rate_status;
	}
}