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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店务未读消息成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderMessageController.getNewInfo:72）。data 恒 7 键：num_type_1/2/3 + date_type_1/2/3 + is_empty。
 * 证据：{@code WorkWechatMessageService.getNewInfo:89-119}——对 k=1..3（1 售后订单/2 待发货订单/3 未妥投订单）
 * COUNT is_read=0 未读数 + 最新一条（add_time DESC,id DESC LIMIT 1，**不限已读**）的 add_time 格式化
 * 「MM月dd日」（Asia/Shanghai；null/0 → 空串）；过滤 distributor_id/company_id/operator_id/msg_type
 * （company/operator 取 Operator JWT）。is_empty：三 num 全 0 且三 date 全空白 → 1，否则 0。
 * 副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="order.message.new")。
 */
@Schema(name = "OrdersMessageNewSuccessEnvelope")
public class OrdersMessageNewSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "未读统计（恒 7 键）")
	public OrdersMessageNewDataDoc data;

	@Schema(name = "OrdersMessageNewData")
	public static class OrdersMessageNewDataDoc {

		@Schema(description = "售后订单消息未读数（msg_type=1，is_read=0）", example = "2")
		public Long num_type_1;

		@Schema(description = "待发货订单消息未读数（msg_type=2，is_read=0）", example = "5")
		public Long num_type_2;

		@Schema(description = "未妥投订单消息未读数（msg_type=3，is_read=0）", example = "0")
		public Long num_type_3;

		@Schema(description = "售后订单最新消息日期（MM月dd日，Asia/Shanghai；不限已读；无消息/时间 0 → 空串）", example = "11月15日")
		public String date_type_1;

		@Schema(description = "待发货订单最新消息日期（同上）", example = "11月16日")
		public String date_type_2;

		@Schema(description = "未妥投订单最新消息日期（同上）", example = "")
		public String date_type_3;

		@Schema(description = "是否全空：三 num 全 0 且三 date 全空白 → 1，否则 0", example = "0")
		public Integer is_empty;
	}
}