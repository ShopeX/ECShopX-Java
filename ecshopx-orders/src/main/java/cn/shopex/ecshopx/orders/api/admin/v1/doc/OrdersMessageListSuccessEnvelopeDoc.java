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
import java.util.List;

/**
 * 仅 OpenAPI 文档；店务消息列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * OrderMessageController.getList:118）。data 恒 2 键 total_count/list。
 * 证据：{@code WorkWechatMessageService.getList:46-87}——COUNT + id DESC 分页 SELECT work_wechat_message
 * WHERE distributor_id/company_id/operator_id/msg_type 精确匹配（company/operator 取 Operator JWT）+ 可选 id 游标（id < cursor）；
 * pageSize>0 → MyBatis-Plus Page(page, pageSize)（page 无 <1 归一，≤0 时 OFFSET 0）；pageSize≤0 → **全量不分页**；
 * total=0 → list []。行恒 9 键（toListRow:161-173，类型证据 WorkWechatMessage 域）。
 * 副作用：无（只读）；GET 不触发 @ShopLog 操作员日志。@Activated(routeAlias="order.message.list")。
 */
@Schema(name = "OrdersMessageListSuccessEnvelope")
public class OrdersMessageListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersMessageListDataDoc data;

	@Schema(name = "OrdersMessageListData")
	public static class OrdersMessageListDataDoc {

		@Schema(description = "满足过滤条件的总数（含游标过滤）", example = "25")
		public Long total_count;

		@Schema(description = "消息行数组（id 降序；每行 9 键；无数据 []）")
		public List<OrdersMessageListRowDoc> list;
	}

	/** 消息行。证据：WorkWechatMessageService.toListRow:161-173 + WorkWechatMessage 域。 */
	@Schema(name = "OrdersMessageListRow")
	public static class OrdersMessageListRowDoc {

		@Schema(description = "消息主键（bigint，自增）", example = "101")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "店铺 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "接收消息操作员 ID", example = "1")
		public Long operator_id;

		@Schema(description = "消息类型：1 售后订单 / 2 待发货订单 / 3 未妥投订单（可 null）", example = "2")
		public Integer msg_type;

		@Schema(description = "消息内容（text，JSON 字符串，含 orderId/afterSalesBn 等键；可 null）", example = "{\"orderId\":\"202311010001\"}")
		public String content;

		@Schema(description = "添加时间（Unix 秒；可 null）", example = "1700000000")
		public Integer add_time;

		@Schema(description = "是否已读：0 未读 / 1 已读（可 null，缺省 0）", example = "0")
		public Integer is_read;

		@Schema(description = "修改时间（Unix 秒；可 null）", example = "1700000000")
		public Integer up_time;
	}
}