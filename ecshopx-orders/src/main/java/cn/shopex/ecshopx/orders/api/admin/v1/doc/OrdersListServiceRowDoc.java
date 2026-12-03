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
 * 仅 OpenAPI 文档；订单列表 service 行（kind=SERVICE/GROUPS_SERVICE/SECKILL_SERVICE，
 * AdminOrderListQueryExecutor.serviceOrderToRow:646-666，恒 17 键；order_id 为 **Long**；items 恒 []）。
 * postProcessor 追加 salesman_info/distributor_info/username/source_name/promoter_user_id/data_masking 等条件键（同 normal 族）。
 * 类型证据 ServiceOrders 域。
 */
@Schema(name = "OrdersListServiceRow", description = "服务订单行（恒 17 键 + post 条件键）")
public class OrdersListServiceRowDoc {

	@Schema(description = "订单号（**Long**）", example = "202311010001")
	public Long order_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "订单标题", example = "示例服务")
	public String title;

	@Schema(description = "门店 ID", example = "0")
	public Long shop_id;

	@Schema(description = "门店名称", example = "示例门店")
	public String store_name;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "服务商品 ID", example = "1")
	public Long item_id;

	@Schema(description = "手机号（遮罩时脱敏）", example = "13800000000")
	public String mobile;

	@Schema(description = "订单种类：normal/groups/seckill", example = "normal")
	public String order_class;

	@Schema(description = "订单状态", example = "PAYED")
	public String order_status;

	@Schema(description = "订单类型（恒 service）", example = "service")
	public String order_type;

	@Schema(description = "订单金额（分，**字符串**）", example = "90")
	public String total_fee;

	@Schema(description = "导购员 ID", example = "0")
	public Long salesman_id;

	@Schema(description = "来源 ID", example = "0")
	public Long source_id;

	@Schema(description = "监控页面 ID", example = "0")
	public Long monitor_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "商品行（service 路径恒 []）", example = "[]")
	public List<Object> items;

	@Schema(description = "推广员用户 ID（条件键：assoc.promoter_user_id>0）", example = "1")
	public Long promoter_user_id;

	@Schema(description = "导购员信息数组（恒 1 元素或 []；33 键，见 OrdersListSalesmanInfoRow）")
	public List<OrdersListSalesmanInfoRowDoc> salesman_info;

	@Schema(description = "导购员手机号（条件键）", example = "13800000000")
	public String salesman_mobile;

	@Schema(description = "导购员姓名（条件键）", example = "张三")
	public String salesman_name;

	@Schema(description = "导购员用户 ID（条件键）", example = "1")
	public Object salesman_user_id;

	@Schema(description = "店铺信息（simple 73 键行或自营占位；无 → []；结构同 OrdersOrderDetailDistributorInfo 子集）")
	public OrdersOrderDetailDistributorInfoDoc distributor_info;

	@Schema(description = "店铺名称（无信息 → 空串）", example = "示例店铺")
	public String distributor_name;

	@Schema(description = "会员用户名（条件键；遮罩时脱敏）", example = "user1")
	public String username;

	@Schema(description = "来源名称（条件键）", example = "示例来源")
	public String source_name;

	@Schema(description = "DataPass 遮罩标记（条件键）", example = "true")
	public Boolean data_masking;
}