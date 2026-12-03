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
 * 仅 OpenAPI 文档；代客下单成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * NormalOrderController.createUserOrder:291-293）。data 恒 27 键延迟建单快照
 * （ShopadminNormalOrderCreateOrchestrator.buildDeferredCreatePayload:112-149）：
 * 固定 4 键 order_id（数字，NormalOrderNumericIdService.generate 预生成）/company_id（数字）/
 * order_status=NOTPAY/pay_status=NOTPAY + od 20 键（format/enrichment 管线固定键，类型证据 OrdersCheckoutDataDoc
 * 与 NormalOrderCreatePrePersistEnrichmentService）+ params 3 键 order_source=shop_offline/promotion=normal/source_from=dianwu。
 * **延迟建单，本端点不落库**：计价/改价/积分抵扣完成后写 Redis 待支付快照
 * （ShopadminDeferredOrderCache.saveWaitPay，key shopadmin:deferred:{company_id}:{order_id}，
 * TTL=auto_cancel_time-now，缺省 900 秒；分布式锁 120 秒），真正落库/扣库存/提交后副作用在下单支付环节
 * （ShopadminDeferredOrderService → ShopadminNormalOrderCreateTransactionalRunner.persistPreparedSnapshot:80-85）。
 * items 行结构复用购物车结算行视图 OrdersCheckoutItemRow（同一 format/enrichment 管线）。
 * @Activated(routeAlias="order.create")。
 */
@Schema(name = "OrdersCreateSuccessEnvelope")
public class OrdersCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "延迟建单快照（恒 27 键；order_status/pay_status 恒 NOTPAY）")
	public OrdersCreateDataDoc data;

	/** 延迟建单快照 27 键。证据：buildDeferredCreatePayload:112-149；od 键类型见 OrdersCheckoutDataDoc。 */
	@Schema(name = "OrdersCreateData")
	public static class OrdersCreateDataDoc {

		@Schema(description = "订单号（**数字**，预生成；支付时才落库）", example = "202311010001")
		public Long order_id;

		@Schema(description = "公司 ID（数字，JWT 注入）", example = "1")
		public Long company_id;

		@Schema(description = "订单状态（恒 NOTPAY 待支付）", example = "NOTPAY")
		public String order_status;

		@Schema(description = "支付状态（恒 NOTPAY 待支付）", example = "NOTPAY")
		public String pay_status;

		@Schema(description = "优惠总额（分；促销+优惠券+改价+专属优惠累加）", example = "0")
		public Integer discount_fee;

		@Schema(description = "订单优惠明细（Map 或 List：促销聚合 type+id→条目 / 优惠券条目数组 / 改价 mark_down 键；条目键 type/id/info/rule/discount_fee/coupon_code/dm_card_code）")
		public Object discount_info;

		@Schema(description = "订单行数组（行结构见 OrdersCheckoutItemRow，同一 format/enrichment 管线）")
		public List<OrdersCheckoutItemRowDoc> items;

		@Schema(description = "商品总额（分；int；行 total_fee 汇总）", example = "9900")
		public Integer item_fee;

		@Schema(description = "市场总额（分；int；=item_fee 初始）", example = "9900")
		public Integer market_fee;

		@Schema(description = "自动取消时间（Unix 秒；now+cancelMinutes*60；offline 365 天，否则平台 order_cancel_time 缺省 15 分钟）", example = "1700000900")
		public Long auto_cancel_time;

		@Schema(description = "会员手机号（会员行 mobile；游客空串）", example = "13800000000")
		public String mobile;

		@Schema(description = "订单标题（首行 item_name；多行追加「等N件商品」）", example = "示例商品")
		public String title;

		@Schema(description = "订单类（恒 shopadmin）", example = "shopadmin")
		public String order_class;

		@Schema(description = "订单类型（od 恒 normal；params 的 normal_shopadmin 不复制到本键）", example = "normal")
		public String order_type;

		@Schema(description = "应付总额（分；**String**；含运费，扣优惠/积分/改价后）", example = "9900")
		public String total_fee;

		@Schema(description = "支付方式（pos/point/deposit/offline 等；积分全额抵扣后改写 point）", example = "pos")
		public String pay_type;

		@Schema(description = "收件方式（ziti 自提 / logistics 物流〔fastbuy〕）", example = "ziti")
		public String receipt_type;

		@Schema(description = "积分抵扣总额（分；积分抵扣后写入）", example = "0")
		public Long point_fee;

		@Schema(description = "使用积分数（int 或空串；point 支付强制 max_point）", example = "0")
		public Object point_use;

		@Schema(description = "经手操作员 ID（String，JWT 注入）", example = "1")
		public String operator_id;

		@Schema(description = "业务员 ID（恒 0）", example = "0")
		public Long salesman_id;

		@Schema(description = "店铺 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "小程序 appid（会员行 wxapp_appid；游客空串）", example = "")
		public String wxa_appid;

		@Schema(description = "公众号 appid（会员行 woa_appid；游客空串）", example = "")
		public String authorizer_appid;

		@Schema(description = "订单来源（恒 shop_offline）", example = "shop_offline")
		public String order_source;

		@Schema(description = "促销类型（恒 normal）", example = "normal")
		public String promotion;

		@Schema(description = "来源端（恒 dianwu）", example = "dianwu")
		public String source_from;
	}
}