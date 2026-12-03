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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；订单列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，OrderController.getOrderList:248）。
 * data 恒 4 键 list/pager/filter/datapass_block（AdminOrderListService.getOrderList:105-113）。
 * list 行**四形态**（按 order_type 分派，AdminOrderListTypeRegistry）：缺省 → association 17 键；normal 族/membercard →
 * normal 行（126 基础 + decorate + post）；service 族 → service 17 键；supplier_order → supplier 71 键。
 * filter 为**生效过滤条件回显**（键名运行时决定，含 |in/|like/|gte 等算子后缀；固定必有 company_id；
 * order_type 非空时 registry 写入 order_type/order_class/type）。
 * 副作用：无（只读多表 SELECT + 会员/导购/店铺/来源 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="order.list.get")。
 */
@Schema(name = "OrdersListSuccessEnvelope")
public class OrdersListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 4 键）")
	public OrdersListDataDoc data;

	@Schema(name = "OrdersListData")
	public static class OrdersListDataDoc {

		@Schema(
				description =
						"订单行数组（create_time DESC，order_by=asc 且 order_type 非空时 ASC；**四形态**："
								+ "association 17 键〔见 OrdersListAssociationRow〕/ normal 族〔见 OrdersListNormalRow〕/ "
								+ "service 17 键〔见 OrdersListServiceRow〕/ supplier 71 键〔见 OrdersListSupplierRow〕；本字段建模 normal 族）")
		public List<OrdersListNormalRowDoc> list;

		@Schema(description = "分页信息（恒 3 键）")
		public OrdersListPagerDoc pager;

		@Schema(
				description =
						"生效过滤条件回显（键名运行时决定；固定 company_id；证实键：order_type/order_class/type/pay_type/user_id/"
								+ "order_status/cancel_status/receipt_type/create_time|gte/create_time|lte/order_id|like/order_holder|in/"
								+ "order_class|notin/shop_id|in/salesman_id|in/promoter_user_id/is_prescription_order 等，见 @Operation 入参说明）",
				example = "{\"company_id\":1,\"order_type\":\"normal\",\"order_status\":\"PAYED\",\"cancel_status|in\":[\"NO_APPLY_CANCEL\",\"FAILS\"],\"receipt_type\":\"logistics\"}")
		public Map<String, Object> filter;

		@Schema(description = "DataPass 遮罩开关回显（int；属性/query x-datapass-block 真值解析，非数字真值 → 1）", example = "0")
		public Integer datapass_block;
	}

	@Schema(name = "OrdersListPager")
	public static class OrdersListPagerDoc {

		@Schema(description = "总条数", example = "100")
		public Long count;

		@Schema(description = "页码（≥1 归一）", example = "1")
		public Integer page_no;

		@Schema(description = "每页条数（≥1 归一，缺省 20）", example = "20")
		public Integer page_size;
	}
}