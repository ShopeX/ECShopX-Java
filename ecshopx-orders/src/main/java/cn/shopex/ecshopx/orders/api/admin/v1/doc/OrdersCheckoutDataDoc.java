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
 * 仅 OpenAPI 文档；购物车结算响应 data（订单预览 od；79 固定键 + 20 条件键，共 99 键）。
 * 证据链：OrderCreateFormatDataPortImpl.format:88-415（基础 od + items + 促销合并 + 优惠券 + 定向人群）
 * + ShopadminNormalOrderTempInfoEnrichmentService.apply:79-209（订单元信息/币种/积分规则/积分抵扣/行富化/汇总）
 * + applyPhpResponseTypes:400-443（order_id/company_id/operator_id/total_fee 转 String，item_fee/market_fee/cost_fee 转 int）
 * + NormalOrderPointDeductFormatter.applyIfNeeded:43-95（point_use>0 或 pay_type=point 时提前抵扣；否则跳过，enrichment 仍无条件执行）
 * + NormalOrderCheckoutPointDeductService.applyCheckoutPointDeduct:55-160 + NormalOrderPointDeductionApplyService:94-205
 * + NormalOrderCheckoutCouponFacade.applyOptimalCouponAndSilentDeduction:54-123（coupon_discount/coupon_info/total_fee/discount_fee/discount_info）
 * + NormalOrderMarkdownApplyService.applyMarkdownPipeline:51-86（point_freight_fee/item_total_fee/freight_fee/total_fee/discount_info.mark_down）。
 * **移除键**：order_type_slug/promotion/items_promotion/max_point_ziti（enrichment:203-206）。
 * 金额单位分。discount_info 形态随阶段变化：促销聚合为 Map（type+id → 条目），优惠券追加转 List，改价转 Map（mark_down 键）——故标 Object。
 */
@Schema(name = "OrdersCheckoutData")
public class OrdersCheckoutDataDoc {

	@Schema(description = "公司 ID（String）", example = "1")
	public String company_id;

	@Schema(description = "用户 ID（0 游客）", example = "1")
	public Long user_id;

	@Schema(description = "会员手机号（会员行 mobile；游客空串）", example = "13800000000")
	public String mobile;

	@Schema(description = "店铺 ID", example = "0")
	public Long distributor_id;

	@Schema(description = "门店 ID（恒 0）", example = "0")
	public Long shop_id;

	@Schema(description = "收件方式（ziti 自提 / logistics 物流〔fastbuy〕）", example = "ziti")
	public String receipt_type;

	@Schema(description = "订单类型（恒 normal）", example = "normal")
	public String order_type;

	@Schema(description = "订单类（恒 shopadmin）", example = "shopadmin")
	public String order_class;

	@Schema(description = "是否在线订单（恒 false）", example = "false")
	public Boolean is_online_order;

	@Schema(description = "是否用平台库存（fastbuy 1，否则 0）", example = "0")
	public Integer uses_platform_item_stock;

	@Schema(description = "订单来源（恒 shop_offline）", example = "shop_offline")
	public String order_source;

	@Schema(description = "支付方式（pos/point/deposit/offline 等；积分全额抵扣后改写 point）", example = "pos")
	public String pay_type;

	@Schema(description = "经手操作员 ID（String）", example = "1")
	public String operator_id;

	@Schema(description = "业务员 ID（恒 0）", example = "0")
	public Long salesman_id;

	@Schema(description = "运费（分；积分抵扣/改价后调整）", example = "0")
	public Long freight_fee;

	@Schema(description = "积分抵扣总额（分；积分抵扣后写入）", example = "0")
	public Long point_fee;

	@Schema(description = "使用积分数（int 或空串；point 支付强制 max_point）", example = "0")
	public Object point_use;

	@Schema(description = "订单备注", example = "")
	public String remark;

	@Schema(description = "公众号 appid（会员行 woa_appid；游客空串）", example = "")
	public String authorizer_appid;

	@Schema(description = "小程序 appid（会员行 wxapp_appid；游客空串）", example = "")
	public String wxa_appid;

	@Schema(description = "订单优惠明细（Map 或 List：促销聚合 type+id→条目 / 优惠券条目数组 / 改价 mark_down 键；条目键 type/id/info/rule/discount_fee/coupon_code/dm_card_code）")
	public Object discount_info;

	@Schema(description = "优惠总额（分；促销+优惠券+改价+专属优惠累加）", example = "0")
	public Integer discount_fee;

	@Schema(description = "会员优惠（分；购物车 meta member_discount）", example = "0")
	public Long member_discount;

	@Schema(description = "商品优惠（分；=discount_fee 促销部分）", example = "0")
	public Integer goods_discount;

	@Schema(description = "订单持有者（恒 self）", example = "self")
	public String order_holder;

	@Schema(description = "订单行数组（见 OrdersCheckoutItemRow）")
	public List<OrdersCheckoutItemRowDoc> items;

	@Schema(description = "商品总额（分；int；行 total_fee 汇总）", example = "9900")
	public Integer item_fee;

	@Schema(description = "应付总额（分；String；含运费，扣优惠/积分/改价后）", example = "9900")
	public String total_fee;

	@Schema(description = "市场总额（分；int；=item_fee 初始）", example = "9900")
	public Integer market_fee;

	@Schema(description = "订单标题（首行 item_name；多行追加「等N件商品」）", example = "示例商品等2件商品")
	public String title;

	@Schema(description = "订单 ID（String；NumericIdService 生成）", example = "202311010001")
	public String order_id;

	@Schema(description = "订单状态（恒 NOTPAY）", example = "NOTPAY")
	public String order_status;

	@Schema(description = "自动取消时间（Unix 秒；now+cancelMinutes*60；offline 365 天，否则平台 order_cancel_time 缺省 15 分钟）", example = "1700000900")
	public Long auto_cancel_time;

	@Schema(description = "门店名称（恒空串）", example = "")
	public String store_name;

	@Schema(description = "是否分销（distributor_id>0）", example = "false")
	public Boolean is_distribution;

	@Schema(description = "操作员描述（恒空串）", example = "")
	public String operator_desc;

	@Schema(description = "推广员用户 ID（恒 0）", example = "0")
	public Integer promoter_user_id;

	@Schema(description = "推广员门店 ID（恒 0）", example = "0")
	public Integer promoter_shop_id;

	@Schema(description = "销售业务员店铺 ID（distributor_id>0 时 String，否则 0）", example = "0")
	public Object sale_salesman_distributor_id;

	@Schema(description = "绑定业务员 ID（恒 0）", example = "0")
	public Integer bind_salesman_id;

	@Schema(description = "绑定业务员店铺 ID（恒 0）", example = "0")
	public Integer bind_salesman_distributor_id;

	@Schema(description = "聊天 ID（恒 0；paramBuilder 不复制 chat_id）", example = "0")
	public Integer chat_id;

	@Schema(description = "第三方参数（恒 []）")
	public List<Object> third_params;

	@Schema(description = "获取积分类型（恒 1）", example = "1")
	public Integer get_point_type;

	@Schema(description = "是否分润（恒 1）", example = "1")
	public Integer is_profitsharing;

	@Schema(description = "分润比例（恒空串）", example = "")
	public String profitsharing_rate;

	@Schema(description = "包装（恒空串）", example = "")
	public String pack;

	@Schema(description = "运费类型（恒 cash）", example = "cash")
	public String freight_type;

	@Schema(description = "自配时间（恒 0；paramBuilder 不复制 self_delivery_time）", example = "0")
	public Integer self_delivery_time;

	@Schema(description = "业务员信息（恒空值三键）")
	public SalespersonInfoDoc salespersonInfo;

	@Schema(description = "发票状态（恒空串）", example = "")
	public String invoice_status;

	@Schema(description = "是否物流（fastbuy true，否则 false）", example = "false")
	public Boolean is_logistics;

	@Schema(description = "商品积分（恒 0）", example = "0")
	public Integer item_point;

	@Schema(description = "积分（0 或积分抵扣后 String）", example = "0")
	public Object point;

	@Schema(description = "佣金（恒 0）", example = "0")
	public Integer commission_fee;

	@Schema(description = "总返利（恒 0）", example = "0")
	public Integer total_rebate;

	@Schema(description = "供应商运费（恒 []）")
	public List<Object> supplier_freight_fee;

	@Schema(description = "是否门店屏（恒 0；paramBuilder 不复制 isShopScreen）", example = "0")
	public Integer is_shopscreen;

	@Schema(description = "来源 ID（恒 0）", example = "0")
	public Integer source_id;

	@Schema(description = "监控 ID（恒 0）", example = "0")
	public Integer monitor_id;

	@Schema(description = "收件人姓名", example = "张三")
	public String receiver_name;

	@Schema(description = "收件人手机号", example = "13800000000")
	public String receiver_mobile;

	@Schema(description = "支付渠道（恒 null；paramBuilder 不复制 pay_channel）")
	public String pay_channel;

	@Schema(description = "APP 支付类型（恒 07）", example = "07")
	public String app_pay_type;

	@Schema(description = "商户 ID（String；店铺 merchant_id，缺省 0）", example = "0")
	public String merchant_id;

	@Schema(description = "币种（公司默认币种，缺省 CNY）", example = "CNY")
	public String fee_type;

	@Schema(description = "汇率（公司默认汇率，缺省 1.0）", example = "1.0")
	public Object fee_rate;

	@Schema(description = "货币符号（缺省 ￥）", example = "￥")
	public String fee_symbol;

	@Schema(description = "积分规则（恒 14 键，见 OrdersCheckoutPointRule）")
	public OrdersCheckoutPointRuleDoc point_rule;

	@Schema(description = "会员可用积分（int；余额减冻结，最低 0；游客 0）", example = "100")
	public Integer user_point;

	@Schema(description = "商品总数量（行 num 汇总）", example = "2")
	public Integer totalItemNum;

	@Schema(description = "成本总额（分；int；行 cost_fee 汇总）", example = "10000")
	public Integer cost_fee;

	@Schema(description = "商品净额（分；total_fee-freight+point_fee_item+coupon_discount+promotion_discount+member_discount）", example = "9900")
	public Long item_fee_new;

	@Schema(description = "来源（恒 dianwu）", example = "dianwu")
	public String source_from;

	@Schema(description = "促销优惠总额（分；int；discount_info List 中 full_minus/full_discount/member_tag_targeted_promotion 之和，applyPromotionDiscountFromDiscountInfo:462-478）", example = "0")
	public Integer promotion_discount;

	@Schema(description = "积分抵扣规则（恒 3 键；关闭时 deduct_proportion_limit=0/deduct_point=0/full_amount=false）")
	public DeductPointRuleDoc deduct_point_rule;

	@Schema(description = "最大可用积分（int；关闭 0）", example = "0")
	public Integer max_point;

	@Schema(description = "限制积分（int；关闭 0）", example = "0")
	public Integer limit_point;

	@Schema(description = "是否开启积分抵扣（布尔）", example = "false")
	public Boolean is_open_deduct_point;

	@Schema(description = "自提码（String；条件键，ziti 时随机 6 位）", example = "123456")
	public String ziti_code;

	@Schema(description = "自提状态（条件键，ziti 时 PENDING）", example = "PENDING")
	public String ziti_status;

	@Schema(description = "收件人邮编（条件键，请求透传）", example = "200000")
	public Object receiver_zip;

	@Schema(description = "收件人省（条件键，请求透传）", example = "上海市")
	public Object receiver_state;

	@Schema(description = "收件人市（条件键，请求透传）", example = "上海市")
	public Object receiver_city;

	@Schema(description = "收件人区（条件键，请求透传）", example = "黄浦区")
	public Object receiver_district;

	@Schema(description = "收件人详细地址（条件键，请求透传）", example = "示例路 1 号")
	public Object receiver_address;

	@Schema(description = "绑定授权码（条件键，游客随机 6 位）", example = "123456")
	public String bind_auth_code;

	@Schema(description = "积分升值活动（条件键，upvaluation>1；3 键 upvaluation/uppoints/max_up_point）")
	public PointUpvaluationDoc pointupvaluation;

	@Schema(description = "最大升值积分（条件键，积分升值时）", example = "0")
	public Object max_uppoint;

	@Schema(description = "商品积分抵扣额（分；条件键，积分抵扣时）", example = "0")
	public Long point_fee_item;

	@Schema(description = "实际使用积分（String；条件键，积分抵扣时）", example = "100")
	public String real_use_point;

	@Schema(description = "自提实际使用积分（String；条件键，积分抵扣时）", example = "100")
	public String real_use_point_ziti;

	@Schema(description = "积分抵扣前总额快照（分；条件键，积分抵扣时）", example = "9900")
	public Long before_point_deduction_total_fee;

	@Schema(description = "运费抵扣积分（条件键，积分抵运费时）", example = "0")
	public Integer freight_point;

	@Schema(description = "运费抵扣金额（分；条件键，积分抵运费时）", example = "0")
	public Integer freight_point_fee;

	@Schema(description = "优惠券优惠（分；条件键，优惠券应用时）", example = "0")
	public Integer coupon_discount;

	@Schema(description = "优惠券信息（条件键，优惠券应用时；7 键 id/coupon_code/info/dm_card_code/type/rule/discount_fee）")
	public CouponInfoDoc coupon_info;

	@Schema(description = "积分运费抵扣额（分；条件键，改价时计算）", example = "0")
	public Integer point_freight_fee;

	@Schema(description = "商品总额（分；条件键，改价时 total_fee-freight_fee）", example = "9900")
	public Long item_total_fee;

	/** 业务员信息（恒空值）。证据：salespersonInfoEmpty:541-547。 */
	@Schema(name = "OrdersCheckoutSalespersonInfo")
	public static class SalespersonInfoDoc {
		@Schema(description = "业务员用户 ID（恒空串）", example = "")
		public String user_id;
		@Schema(description = "业务员姓名（恒空串）", example = "")
		public String name;
		@Schema(description = "业务员手机号（恒空串）", example = "")
		public String mobile;
	}

	/** 积分抵扣规则（恒 3 键）。证据：deductRuleClosed / buildDeductPointRule。 */
	@Schema(name = "OrdersCheckoutDeductPointRule")
	public static class DeductPointRuleDoc {
		@Schema(description = "抵扣上限比例（关闭 0）", example = "100")
		public Object deduct_proportion_limit;
		@Schema(description = "抵扣积分比例（关闭 0）", example = "100")
		public Object deduct_point;
		@Schema(description = "是否全额抵扣（订单总额==最大可抵金额）", example = "false")
		public Boolean full_amount;
	}

	/** 积分升值活动（3 键）。证据：applyCheckoutPointDeduct pointupvaluation puts。 */
	@Schema(name = "OrdersCheckoutPointUpvaluation")
	public static class PointUpvaluationDoc {
		@Schema(description = "升值倍数", example = "2")
		public Object upvaluation;
		@Schema(description = "升值积分", example = "100")
		public Object uppoints;
		@Schema(description = "最大升值积分（String）", example = "100")
		public String max_up_point;
	}

	/** 优惠券信息（7 键）。证据：NormalOrderCheckoutCouponFacade.buildCouponDiscountInfoEntry:592-607。 */
	@Schema(name = "OrdersCheckoutCouponInfo")
	public static class CouponInfoDoc {
		@Schema(description = "券 ID（card_id）", example = "1")
		public String id;
		@Schema(description = "券码", example = "CP001")
		public String coupon_code;
		@Schema(description = "券标题", example = "满100减10")
		public String info;
		@Schema(description = "DM 券码", example = "")
		public String dm_card_code;
		@Schema(description = "类型（cash_discount/discount）", example = "cash_discount")
		public String type;
		@Schema(description = "规则描述（代金券满X元减Y元）", example = "代金券满100元减10元")
		public String rule;
		@Schema(description = "优惠金额（分；String）", example = "1000")
		public String discount_fee;
	}
}