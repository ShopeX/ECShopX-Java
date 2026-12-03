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
 * 仅 OpenAPI 文档；订单发货成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，OrderController.delivery:633-635）。
 * **两种成功形态**：
 * 1) normal 实体族（normal/normal_shopadmin/normal_groups/normal_drug/normal_*，AdminOrderDeliveryService.isNormalPhysicalFamily:133-147）
 *    → data 恒 35 键订单关联视图（OrderAssociationAssociationDataAssembler.toAssociationDataMap:36-80，发货后重读行；
 *    delivery_status=DONE/PARTAIL，DONE 时 order_status=WAIT_BUYER_CONFIRM、delivery_time/update_time 本次写入）；
 * 2) service 及 service_ 前缀/bargain/normal_bargain/其余非 normal 族 → 服务返回 null（:109-117）→ ApiResult NON_NULL → **data 省略**，
 *    仅 {code:200,msg:"success"}（无副作用）。
 * 字段类型证据：OrderAssociations 域（orders_associations）。coupon_discount_desc/member_discount_desc 为存储 JSON 解码
 * （decodeJsonFlexible:82-88，任意 JSON 值；空白/解码失败 → []）。
 * 副作用（@Transactional，AdminNormalOrderDeliveryCoreService:142-347）：INSERT orders_delivery/orders_delivery_items；
 * UPDATE normal_orders_items/orders_normal_orders/order_associations/条件 supplier_order；Redis 读 kuaidiTypeOpenConfig +
 * merchant 自动单号 DeliveryNo 自增；流程日志 publish（订单发货）；提交后异步 dispatch：微信发货信息/normal-order-delivery
 * 营销中心 fan-out/SaasErp 同步（有 SUCCESS trade 时）/第三方 trade 更新；发货成功通知（sep 逐商品）；@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="order.delivery")。
 */
@Schema(name = "OrdersDeliverySuccessEnvelope")
public class OrdersDeliverySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "订单关联视图（恒 35 键；**非 normal 实体族成功时本键省略**）")
	public OrdersDeliveryDataDoc data;

	/** 订单关联 35 键。证据：toAssociationDataMap:38-78；类型见 OrderAssociations 域。 */
	@Schema(name = "OrdersDeliveryData")
	public static class OrdersDeliveryDataDoc {

		@Schema(description = "订单号", example = "202311010001")
		public Long order_id;

		@Schema(description = "公众号 appid（可 null）", example = "")
		public String authorizer_appid;

		@Schema(description = "小程序 appid（可 null）", example = "wx1234567890")
		public String wxa_appid;

		@Schema(description = "订单标题（可 null）", example = "示例商品")
		public String title;

		@Schema(description = "订单金额（分；可 null）", example = "90")
		public Long total_fee;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "店铺 ID（可 null）", example = "0")
		public Long shop_id;

		@Schema(description = "店铺名称（可 null）", example = "示例店铺")
		public String store_name;

		@Schema(description = "用户 ID（可 null）", example = "1")
		public Long user_id;

		@Schema(description = "导购员 ID（可 null）", example = "0")
		public Long salesman_id;

		@Schema(description = "推广员 user_id（可 null）", example = "0")
		public Long promoter_user_id;

		@Schema(description = "推广员店铺 ID（实际为推广员 user_id；可 null）", example = "0")
		public Long promoter_shop_id;

		@Schema(description = "订单来源 ID（可 null）", example = "0")
		public Long source_id;

		@Schema(description = "订单监控页面 ID（可 null）", example = "0")
		public Long monitor_id;

		@Schema(description = "手机号（可 null）", example = "13800000000")
		public String mobile;

		@Schema(description = "订单种类：normal/groups/community/bargain/seckill/shopguide 等", example = "normal")
		public String order_class;

		@Schema(description = "订单类型：service/bargain/distribution/normal（可 null）", example = "normal")
		public String order_type;

		@Schema(description = "订单状态（整单发货完成后 WAIT_BUYER_CONFIRM；枚举 DONE/PAYED/NOTPAY/CANCEL/WAIT_BUYER_CONFIRM）", example = "WAIT_BUYER_CONFIRM")
		public String order_status;

		@Schema(description = "订单创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "订单更新时间（Unix 秒；本次发货刷新；可 null）", example = "1700000000")
		public Integer update_time;

		@Schema(description = "是否分销订单", example = "false")
		public Boolean is_distribution;

		@Schema(description = "订单总分销金额（分）", example = "0")
		public Integer total_rebate;

		@Schema(description = "快递公司编码（本次发货写入；可 null）", example = "SF")
		public String delivery_corp;

		@Schema(description = "快递单号（本次发货写入；可 null）", example = "SF1234567890")
		public String delivery_code;

		@Schema(description = "会员折扣金额（分）", example = "0")
		public Integer member_discount;

		@Schema(description = "优惠券抵扣金额（分）", example = "10")
		public Integer coupon_discount;

		@Schema(
				description = "优惠券使用详情（存储 JSON 解码为任意 JSON 值；空白/解码失败 → []；键集运行时决定，证据 decodeJsonFlexible:82-88）",
				example = "[]")
		public Object coupon_discount_desc;

		@Schema(
				description = "会员折扣使用详情（存储 JSON 解码为任意 JSON 值；空白/解码失败 → []；键集运行时决定，证据 decodeJsonFlexible:82-88）",
				example = "[]")
		public Object member_discount_desc;

		@Schema(description = "发货状态（本次发货后 DONE 整单 / PARTAIL 部分；域枚举注释含 PENDING）", example = "DONE")
		public String delivery_status;

		@Schema(description = "发货时间（Unix 秒；整单完成时本次写入；可 null）", example = "1700000000")
		public Integer delivery_time;

		@Schema(description = "取消状态：NO_APPLY_CANCEL/WAIT_PROCESS/REFUND_PROCESS/SUCCESS/FAILS", example = "NO_APPLY_CANCEL")
		public String cancel_status;

		@Schema(description = "订单完成时间（Unix 秒；可 null）", example = "0")
		public Long end_time;

		@Schema(description = "货币类型（缺省 CNY）", example = "CNY")
		public String fee_type;

		@Schema(description = "货币汇率（缺省 1）", example = "1.0")
		public Float fee_rate;

		@Schema(description = "货币符号（缺省 ￥）", example = "￥")
		public String fee_symbol;
	}
}