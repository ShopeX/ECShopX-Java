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

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersCheckoutDataDoc;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；H5 运费优惠信息（结算预览）成功信封（标准 ApiResult，front WxappOrderController.getOrderFreightFeeInfo）。
 * data 主形态=订单预览 od（allOf 复用 OrdersCheckoutData 基础键；**注意与 admin checkout 差异**：
 * 本链路不执行 shopadmin enrichment 的 applyPhpResponseTypes/移除键——order_type_slug/promotion/items_promotion/max_point_ziti
 * **保留**，金额类型保持 format 原样：company_id/order_id Long、item_fee/market_fee String、total_fee Long、行数值键不转字符串）。
 * wxapp 富化（WxappNormalOrderTempInfoEnrichmentService.applyForOnlineWxappPhysicalPreview）：
 * order_id 预生成 Long、order_status=NOTPAY、auto_cancel_time（offline 365 天/平台 order_cancel_time 缺省 15 分钟）、
 * merchant_id Long、pay_channel 回退 pay_type、app_pay_type=07、币种三键、point_rule/user_point/积分抵扣键、
 * 行富化（order_id String/fee 三键/mobile/sale_price String/缺省 22 键）+ totalItemNum/cost_fee/item_fee_new/promotion_discount。
 * 本类差量键：invoice_status（发票配置 Int 0/1）、logistics_items（is_logistics 拆分行数组，结构同 items）、
 * items 重排（recommend 沉底）、identity_id/identity_name/type（iscrossborder=1）、
 * gift_store_adjustments/gift_store_adjust_tip（满赠无货）、deliveryTimeList（merchant 自配）、
 * act_id（normal_groups）、员工购键（purchase_mode/purchase_mode_desc/left_fee/prepaid_payable_fee/extraTips）、
 * store_adjust_block_checkout 阻断形态（见 OrdersFrontFreightFeeBlockData）。
 * normal_groups 移除 receipt_type；receipt_type=logistics 时 normal/pointsmall/employee_purchase 移除 receipt_type。
 * **写副作用**：normal 购物车回读失效行回写 is_checked=false；membercard 分支 **INSERT 会员卡订单**
 * （不经 OrderTypeSlugMapper，直接 VipGrade 端口，可达且落库，见 OrdersFrontFreightFeeMembercardData）。
 */
@Schema(name = "OrdersFrontFreightFeeSuccessEnvelope")
public class OrdersFrontFreightFeeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**三形态**：订单预览 od（主）/ 库存阻断 block / 会员卡订单（order_type=membercard）",
			oneOf = {
				OrdersFrontFreightFeePreviewDataDoc.class,
				OrdersFrontFreightFeeBlockDataDoc.class,
				OrdersFrontFreightFeeMembercardDataDoc.class
			})
	public Object data;

	@Schema(name = "OrdersFrontFreightFeePreviewData", allOf = {OrdersCheckoutDataDoc.class},
			description = "订单预览 od（基础键见 OrdersCheckoutData；类型差异与差量键见类注释——本链路无 phpTypes 转换/移除键）")
	public static class OrdersFrontFreightFeePreviewDataDoc {

		@Schema(description = "公司 ID（**Long**，非 admin String）", example = "38")
		public Long company_id;

		@Schema(description = "订单 ID（**Long 预生成**，不落库〔membercard 除外〕）", example = "202612070001")
		public Long order_id;

		@Schema(description = "商品总额（**分字符串** format 原样）", example = "20000")
		public String item_fee;

		@Schema(description = "应付总额（**分 Long**；含运费扣优惠/积分/券）", example = "20500")
		public Long total_fee;

		@Schema(description = "市场总额（分字符串）", example = "20000")
		public String market_fee;

		@Schema(description = "订单类型 slug（**本链路保留**，admin 移除）", example = "normal")
		public String order_type_slug;

		@Schema(description = "促销标记（非 wxappOnlineNormal 分支保留；缺省 normal）", example = "normal")
		public String promotion;

		@Schema(description = "行促销数组（**本链路保留**；元素 13 键 company_id/user_id/shop_id/item_id/item_name/item_type/order_type/activity_id/activity_type/activity_name/activity_tag/activity_desc/activity_rule）")
		public List<Map<String, Object>> items_promotion;

		@Schema(description = "最大自提抵扣积分（**本链路保留**；积分抵扣开启时）", example = "0")
		public Object max_point_ziti;

		@Schema(description = "订单行数组（结构见 OrdersCheckoutItemRow；**数值键不转字符串**；recommend 沉底；含 gift/plus_buy/package 子行）")
		public List<Map<String, Object>> items;

		@Schema(description = "物流行数组（is_logistics 真值行拆出，结构同 items；recommend 沉底）")
		public List<Map<String, Object>> logistics_items;

		@Schema(description = "发票状态（Int：配置关闭/CANCEL/WAIT_PROCESS/NOTPAY+apply_type=2 → 0；否则 1）", example = "0")
		public Integer invoice_status;

		@Schema(description = "取消状态（**条件**：od 有 cancel_status 时透传）", example = "NO_APPLY_CANCEL")
		public String cancel_status;

		@Schema(description = "跨境身份证号（**条件**：iscrossborder=1）", example = "310101199001011234")
		public String identity_id;

		@Schema(description = "跨境姓名（**条件**：iscrossborder=1；缺省空串）", example = "张三")
		public String identity_name;

		@Schema(description = "跨境类型（**条件**：iscrossborder=1 恒 1）", example = "1")
		public Integer type;

		@Schema(description = "满赠库存调整（**条件**：赠品无货；元素 9+1 键 item_id/item_name/activity_id/original_num/available_num/receipt_type/other_receipt_available/can_switch_receipt/message[+suggested_receipt_type]）",
				example = "[{\"item_id\":1002,\"item_name\":\"赠品\",\"activity_id\":12,\"original_num\":1,\"available_num\":0,\"receipt_type\":\"logistics\",\"other_receipt_available\":3,\"can_switch_receipt\":true,\"suggested_receipt_type\":\"ziti\",\"message\":\"赠品「赠品」应赠1件，当前配送方式无货，其他配送方式仍有库存\"}]")
		public List<Map<String, Object>> gift_store_adjustments;

		@Schema(description = "满赠库存提示（**条件**：同上；本单赠品在当前配送方式下库存不足：…）", example = "本单赠品在当前配送方式下库存不足：\n赠品「赠品」应赠1件，当前配送方式无货\n该赠品在其他配送方式下仍有库存，可切换配送方式后领取，或继续结算（本单不送该赠品）。")
		public String gift_store_adjust_tip;

		@Schema(description = "同城自配时段（**条件**：receipt_type=merchant 且店铺自配开启 freight_time>0；恒 today/tomorrow 各 {name,date,list[]}）",
				example = "{\"today\":{\"name\":\"今天\",\"date\":\"2026-12-07\",\"list\":[\"10:30\"]},\"tomorrow\":{\"name\":\"明天 周一\",\"date\":\"2026-12-08\",\"list\":[\"08:20-08:40\"]}}")
		public Map<String, Object> deliveryTimeList;

		@Schema(description = "拼团活动 ID（**条件**：normal_groups；字符串）", example = "5")
		public String act_id;

		@Schema(description = "员工购模式（**条件**：normal_employee_purchase；prepaid_point/cash）", example = "cash")
		public String purchase_mode;

		@Schema(description = "员工购模式文案（**条件**：预充点数/现金）", example = "现金")
		public String purchase_mode_desc;

		@Schema(description = "员工购剩余额度（分；**条件**：normal_employee_purchase）", example = "100000")
		public Long left_fee;

		@Schema(description = "预充应付点数（**条件**：prepaid_point 模式）", example = "0")
		public Object prepaid_payable_fee;

		@Schema(description = "员工购提示（**条件**：商品已下架/超过活动限额/超过个人口令通道额度——预览不抛错写此键）", example = "商品已下架")
		public String extraTips;

		@Schema(description = "供应商运费（logistics/ziti 物流行时为**动态键 Map**：key=supplier_id 字符串，value=运费分 Int；覆盖基类 List 形态）",
				example = "{\"3\":500}")
		public Map<String, Integer> supplier_freight_fee;
	}

	@Schema(name = "OrdersFrontFreightFeeBlockData",
			description = "库存阻断形态（store_adjust_block_checkout=true 短路；恒 6 键 + 条件透传键）")
	public static class OrdersFrontFreightFeeBlockDataDoc {

		@Schema(description = "恒 []")
		public List<Object> items;

		@Schema(description = "恒 0", example = "0")
		public Integer item_fee;

		@Schema(description = "恒 0", example = "0")
		public Integer total_fee;

		@Schema(description = "恒 0", example = "0")
		public Integer freight_fee;

		@Schema(description = "恒 0", example = "0")
		public Integer discount_fee;

		@Schema(description = "恒 true", example = "true")
		public Boolean store_adjust_block_checkout;

		@Schema(description = "库存调整明细（**条件**；元素 item_id/item_name/original_num/available_num/receipt_type）",
				example = "[{\"item_id\":1001,\"item_name\":\"示例商品\",\"original_num\":5,\"available_num\":0,\"receipt_type\":\"logistics\"}]")
		public List<Map<String, Object>> store_quantity_adjustments;

		@Schema(description = "调整提示（**条件**；「名」暂无库存/「名」：N件 → M件 + 确认后将切换为自提/快递/同城配送）", example = "「示例商品」暂无库存\n确认后将切换为自提")
		public String store_quantity_adjust_tip;

		@Schema(description = "建议配送方式（**条件**：logistics→ziti；ziti/merchant→logistics）", example = "ziti")
		public String suggested_receipt_type;

		@Schema(description = "当前配送方式（**条件**：入参透传）", example = "logistics")
		public String receipt_type;

		@Schema(description = "公司 ID（**条件**：入参透传）", example = "38")
		public Object company_id;

		@Schema(description = "会员 ID（**条件**：入参透传）", example = "101")
		public Object user_id;

		@Schema(description = "店铺 ID（**条件**：入参透传）", example = "9")
		public Object distributor_id;

		@Schema(description = "订单类型（**条件**：入参透传）", example = "normal")
		public Object order_type;

		@Schema(description = "购物车类型（**条件**：入参透传）", example = "cart")
		public Object cart_type;

		@Schema(description = "发票状态（服务层追加 Int）", example = "0")
		public Integer invoice_status;

		@Schema(description = "恒 []（服务层拆分追加）")
		public List<Object> logistics_items;
	}

	@Schema(name = "OrdersFrontFreightFeeMembercardData",
			description = "会员卡订单形态（order_type=membercard；VipGradeOrderBuyCreateService.createDataForBuy **INSERT vip_grade_order+order_associations**；orderRow+assocRow 合并 47 键 + normalize 补键）")
	public static class OrdersFrontFreightFeeMembercardDataDoc {

		@Schema(description = "订单 ID（Long 已落库）", example = "202612070002")
		public Long order_id;

		@Schema(description = "付费会员等级 ID（Int）", example = "1")
		public Integer vip_grade_id;

		@Schema(description = "等级类型（vip/svip）", example = "vip")
		public String lv_type;

		@Schema(description = "公司 ID（orderRow Int 被 assocRow Long 覆盖）", example = "38")
		public Long company_id;

		@Schema(description = "会员 ID", example = "101")
		public Long user_id;

		@Schema(description = "手机号（orderRow 密文被 assocRow 空串覆盖）", example = "")
		public String mobile;

		@Schema(description = "卡名（等级名）", example = "月卡会员")
		public String title;

		@Schema(description = "单价（分 Int）", example = "9900")
		public Integer price;

		@Schema(description = "价格档对象（price_list 命中项：name/price 元/day/desc 等存储键透传）", example = "{\"name\":\"month\",\"price\":99,\"day\":30}")
		public Map<String, Object> card_type;

		@Schema(description = "折扣（privileges 解析 Int）", example = "95")
		public Integer discount;

		@Schema(description = "恒 0", example = "0")
		public Long shop_id;

		@Schema(description = "店铺 ID（入参 distributor_id）", example = "0")
		public Long distributor_id;

		@Schema(description = "来源 ID（可 null）", example = "null")
		public Long source_id;

		@Schema(description = "恒 sale", example = "sale")
		public String source_type;

		@Schema(description = "监控 ID（可 null）", example = "null")
		public Long monitor_id;

		@Schema(description = "恒 NOTPAY", example = "NOTPAY")
		public String order_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(description = "币种（缺省 CNY）", example = "CNY")
		public String fee_type;

		@Schema(description = "汇率（assocRow Float 覆盖）", example = "1.0")
		public Float fee_rate;

		@Schema(description = "货币符号（缺省 ￥）", example = "￥")
		public String fee_symbol;

		@Schema(description = "公众号 appid（可 null）", example = "null")
		public String authorizer_appid;

		@Schema(description = "小程序 appid（可 null）", example = "null")
		public String wxa_appid;

		@Schema(description = "总额（分 Long=price）", example = "9900")
		public Long total_fee;

		@Schema(description = "门店名（可 null）", example = "null")
		public String store_name;

		@Schema(description = "业务员 ID（缺省 0）", example = "0")
		public Long salesman_id;

		@Schema(description = "推广员 ID（可 null）", example = "null")
		public Long promoter_user_id;

		@Schema(description = "推广员店铺 ID（可 null）", example = "null")
		public Long promoter_shop_id;

		@Schema(description = "恒 memberCard", example = "memberCard")
		public String order_class;

		@Schema(description = "恒 memberCard", example = "memberCard")
		public String order_type;

		@Schema(description = "创建时间（assocRow Unix 秒）", example = "1765123200")
		public Integer create_time;

		@Schema(description = "更新时间（assocRow 可 null）", example = "null")
		public Integer update_time;

		@Schema(description = "是否分销（缺省 false）", example = "false")
		public Boolean is_distribution;

		@Schema(description = "恒 0", example = "0")
		public Integer total_rebate;

		@Schema(description = "快递公司（可 null）", example = "null")
		public String delivery_corp;

		@Schema(description = "快递单号（可 null）", example = "null")
		public String delivery_code;

		@Schema(description = "恒 0", example = "0")
		public Integer member_discount;

		@Schema(description = "恒 0", example = "0")
		public Integer coupon_discount;

		@Schema(description = "券优惠说明（缺省空串）", example = "")
		public String coupon_discount_desc;

		@Schema(description = "会员优惠说明（缺省空串）", example = "")
		public String member_discount_desc;

		@Schema(description = "发货状态（缺省 PENDING）", example = "PENDING")
		public String delivery_status;

		@Schema(description = "发货时间（可 null）", example = "null")
		public Integer delivery_time;

		@Schema(description = "取消状态（缺省 NO_APPLY_CANCEL）", example = "NO_APPLY_CANCEL")
		public String cancel_status;

		@Schema(description = "结束时间（可 null）", example = "null")
		public Long end_time;

		@Schema(description = "优惠额（normalize 补 0）", example = "0")
		public Integer discount_fee;

		@Schema(description = "优惠明细（normalize 补 {}）", example = "{}")
		public Map<String, Object> discount_info;

		@Schema(description = "拼团 ID（normalize 补 null）", example = "null")
		public Object team_id;

		@Schema(description = "积分（normalize 补 0）", example = "0")
		public Integer point;

		@Schema(description = "处方状态（normalize 补 0）", example = "0")
		public Integer prescription_status;

		@Schema(description = "发票状态（服务层追加 Int）", example = "0")
		public Integer invoice_status;

		@Schema(description = "恒 []（服务层拆分追加）")
		public List<Object> logistics_items;
	}
}