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
 * 仅 OpenAPI 文档；管理端订单详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * OrderController.getOrderDetail:229-242 → AdminOrderDetailService.getOrderDetail:92-207）。
 * data 8 键上限：bundle 5 键（orderInfo/tradeInfo/tradeList/cancelData/afterSaleInfo）
 * + profit + distributor + community_activity（**条件键：仅 order_class=community**）。
 * checkaftersales=true：afterSaleInfo 恒 {list,total_count} 信封（无售后 list=[]）。
 * parity：cancelData 空 {} → []；tradeInfo/tradeList camelCase 51 键；profit 23 键字符串化 + rule 解码 + 三个 info 空→[]。
 * **只读**：SELECT + Redis 读（取消设置/线下支付/支付类型描述/自配送规则/平台售后设置）；无 DB 写/异步/第三方；GET 不触发 @ShopLog。
 * @Activated(routeAlias="order.info.get")。
 */
@Schema(name = "OrdersOrderDetailSuccessEnvelope")
public class OrdersOrderDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "订单详情（8 键上限；community_activity 条件出现）")
	public OrdersOrderDetailDataDoc data;

	@Schema(name = "OrdersOrderDetailData")
	public static class OrdersOrderDetailDataDoc {

		@Schema(description = "订单信息（163 键上限，见 OrdersOrderDetailOrderInfo）")
		public OrdersOrderDetailOrderInfoDoc orderInfo;

		@Schema(description = "最新交易（camelCase 51 键，见 OrdersOrderDetailTradeRow；time_expire/time_start 倒序首条；无交易 {}）")
		public OrdersOrderDetailTradeRowDoc tradeInfo;

		@Schema(description = "支付成功交易列表（trade_state=SUCCESS 子集；无 []）")
		public List<OrdersOrderDetailTradeRowDoc> tradeList;

		@Schema(description = "取消申请（cancel_status 非 NO_APPLY_CANCEL 且存在行 → 9 键；**否则 parity 归一 []**）")
		public OrdersOrderDetailCancelDataDoc cancelData;

		@Schema(description = "售后列表信封（checkaftersales=true 恒 {list,total_count}；create_time 升序，aftersales_bn 非 null 主单）")
		public OrdersOrderDetailAfterSaleInfoDoc afterSaleInfo;

		@Schema(description = "分润信息（无 order_profit 行 → **[]**；有 → 30 键对象，见 OrdersOrderDetailProfit）")
		public OrdersOrderDetailProfitDoc profit;

		@Schema(description = "店铺信息（=orderInfo.distributor_info **同一对象**，77 键上限）")
		public OrdersOrderDetailDistributorInfoDoc distributor;

		@Schema(description = "团购活动（**条件键：仅 order_class=community 出现**；18 键；无关联行 null）")
		public OrdersOrderDetailCommunityActivityDoc community_activity;
	}

	/** 取消申请。证据：AdminNormalOrderDetailService.cancelToMap:497-509。 */
	@Schema(name = "OrdersOrderDetailCancelData", description = "取消申请（9 键；无申请时本键为 []）")
	public static class OrdersOrderDetailCancelDataDoc {

		@Schema(description = "取消单号（字符串化）", example = "1")
		public String cancel_id;

		@Schema(description = "订单号（字符串化）", example = "202311010001")
		public String order_id;

		@Schema(description = "公司 ID（字符串化）", example = "1")
		public String company_id;

		@Schema(description = "取消来源（字符串化）", example = "buyer")
		public String cancel_from;

		@Schema(description = "取消原因（可 null）", example = "")
		public String cancel_reason;

		@Schema(description = "退款状态（可 null）", example = "")
		public String refund_status;

		@Schema(description = "进度（缺省 0）", example = "0")
		public Integer progress;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer update_time;
	}

	/** 售后列表信封。证据：buildAftersalesListEnvelope:364-376。 */
	@Schema(name = "OrdersOrderDetailAfterSaleInfo")
	public static class OrdersOrderDetailAfterSaleInfoDoc {

		@Schema(description = "售后主单行数组（40 键，见 OrdersOrderDetailAftersalesRow；无 → []）")
		public List<OrdersOrderDetailAftersalesRowDoc> list;

		@Schema(description = "总条数（=list.size）", example = "0")
		public Integer total_count;
	}

	/** 团购活动。证据：AdminOrderDetailService.communityRelToMap:316-337；类型见 CommunityOrderRelActivity 域。 */
	@Schema(name = "OrdersOrderDetailCommunityActivity")
	public static class OrdersOrderDetailCommunityActivityDoc {

		@Schema(description = "订单号", example = "202311010001")
		public Long order_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "团长 ID", example = "5")
		public Long chief_id;

		@Schema(description = "团长名称（可 null）", example = "张三")
		public String chief_name;

		@Schema(description = "团长头像（可 null）", example = "")
		public String chief_avatar;

		@Schema(description = "活动 ID", example = "1")
		public Long activity_id;

		@Schema(description = "活动名称（可 null）", example = "示例社区团购活动")
		public String activity_name;

		@Schema(description = "自提点名称（可 null）", example = "示例小区自提点")
		public String ziti_name;

		@Schema(description = "自提点地址（可 null）", example = "示例路 1 号")
		public String ziti_address;

		@Schema(description = "经度（ziti_lng）", example = "121.47")
		public String lng;

		@Schema(description = "纬度（ziti_lat）", example = "31.23")
		public String lat;

		@Schema(description = "自提联系人（可 null）", example = "张三")
		public String ziti_contact_user;

		@Schema(description = "自提联系电话（可 null）", example = "13800000000")
		public String ziti_contact_mobile;

		@Schema(description = "活动交易号", example = "1")
		public Integer activity_trade_no;

		@Schema(description = "扩展数据（可 null）", example = "")
		public String extra_data;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "返利比例（**字符串**，缺省 \"0\"）", example = "5")
		public String rebate_ratio;
	}

	/**
	 * 分润信息。证据：AdminOrderDetailService.profitToMap:284-314（27 列，类型见 OrderProfit 域）
	 * + buildProfitPayload:252-274（distributor_info/seller_info/popularize_seller_info）
	 * + parity formatProfitForResponse:512-533（23 键字符串化 null→"0"；rule JSON 解码；三个 info 空 map/null → []）。
	 */
	@Schema(name = "OrdersOrderDetailProfit", description = "分润信息（30 键；无 order_profit 行时本键为 []）")
	public static class OrdersOrderDetailProfitDoc {

		@Schema(description = "分润行 ID（**字符串化**）", example = "1")
		public String id;

		@Schema(description = "订单号（**字符串化**）", example = "202311010001")
		public String order_id;

		@Schema(description = "分润状态（**字符串化**）", example = "0")
		public String order_profit_status;

		@Schema(description = "公司 ID（**字符串化**）", example = "1")
		public String company_id;

		@Schema(description = "总金额（分；**字符串化**）", example = "90")
		public String total_fee;

		@Schema(description = "实付金额（分；**字符串化**）", example = "90")
		public String pay_fee;

		@Schema(description = "分润类型（未字符串化）", example = "0")
		public Integer profit_type;

		@Schema(description = "用户 ID（**字符串化**）", example = "1")
		public String user_id;

		@Schema(description = "经销商 ID（**字符串化**）", example = "0")
		public String dealer_id;

		@Schema(description = "分润店铺 ID（**字符串化**）", example = "0")
		public String distributor_id;

		@Schema(description = "订单店铺 ID（**字符串化**）", example = "0")
		public String order_distributor_id;

		@Schema(description = "店铺 nid（**字符串化**）", example = "0")
		public String distributor_nid;

		@Schema(description = "导购员 ID（**字符串化**）", example = "0")
		public String seller_id;

		@Schema(description = "推广店铺 ID（**字符串化**）", example = "0")
		public String popularize_distributor_id;

		@Schema(description = "推广导购员 ID（**字符串化**）", example = "0")
		public String popularize_seller_id;

		@Schema(description = "自营分润（**字符串化**）", example = "0")
		public String proprietary;

		@Schema(description = "推广自营分润（**字符串化**）", example = "0")
		public String popularize_proprietary;

		@Schema(description = "经销商分润（**字符串化**）", example = "0")
		public String dealers;

		@Schema(description = "店铺分润（**字符串化**）", example = "0")
		public String distributor;

		@Schema(description = "导购分润（**字符串化**）", example = "0")
		public String seller;

		@Schema(description = "推广店铺分润（**字符串化**）", example = "0")
		public String popularize_distributor;

		@Schema(description = "推广导购分润（**字符串化**）", example = "0")
		public String popularize_seller;

		@Schema(description = "佣金（**字符串化**）", example = "0")
		public String commission;

		@Schema(description = "分润规则（存储 JSON 字符串解码为 map；解码失败原样字符串；null → null；键集运行时决定）", example = "{}")
		public Object rule;

		@Schema(description = "计划关闭时间（**字符串化**）", example = "0")
		public String plan_close_time;

		@Schema(description = "创建时间（Unix 秒；未字符串化）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；未字符串化）", example = "1700000000")
		public Integer updated;

		@Schema(
				description = "分润店铺信息（distributor_id>0 → getDistributorInfoSimple toApiRow **73 键原样**〔无 formatted 覆盖/parity 变换；"
						+ "键集 = OrdersOrderDetailDistributorInfo 去除 store_name/store_address/phone/selfDeliveryRule，"
						+ "company_id/review_status 为原始 Long/Boolean〕；≤0/查无 → **[]**）",
				example = "[]")
		public Object distributor_info;

		@Schema(description = "导购员信息（seller_id>0 且查得 → 5 键；否则 **[]**）")
		public OrdersOrderDetailSellerInfoDoc seller_info;

		@Schema(description = "推广导购员信息（popularize_seller_id>0 且查得 → 5 键；否则 **[]**）")
		public OrdersOrderDetailSellerInfoDoc popularize_seller_info;
	}

	/** 导购员 5 键。证据：AdminOrderDetailSalespersonLookupPortImpl:51-57。 */
	@Schema(name = "OrdersOrderDetailSellerInfo")
	public static class OrdersOrderDetailSellerInfoDoc {

		@Schema(description = "导购员 ID", example = "1")
		public Long salesperson_id;

		@Schema(description = "姓名（可 null）", example = "张三")
		public String name;

		@Schema(description = "手机号（可 null）", example = "13800000000")
		public String mobile;

		@Schema(description = "工号（可 null）", example = "")
		public String number;

		@Schema(description = "店铺名称（可 null）", example = "示例店铺")
		public String shop_name;
	}
}
