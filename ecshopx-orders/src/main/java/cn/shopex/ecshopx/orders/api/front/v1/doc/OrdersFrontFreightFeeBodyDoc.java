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
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 运费优惠信息（结算预览）请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据链：CartController→WxappOrderController.getOrderFreightFeeInfo → WxappOrderParamMergeSupport.applyDefaultsAndAuthForFreightFee
 * → WxappOrderFreightFeeService.getOrderFreightFeeInfo → WxappOrderTypeRegistry.getOrderTempInfo（order_type 路由 17 slug）
 * → WxappPhysicalNormalOrderCreateSupport → WxappNormalOrderCreateOrchestrator.getOrderTempInfo。
 * company_id 三级回退（claims → H5_COMPANY_ID 属性 → query company_id），全缺 → 真实 401；user_id 缺省 0（匿名）。
 * mobile/nickname/authorizer_appid/wxa_appid/wxapp_appid/alipay_appid 由 claims 强制覆写（body 传值无效）。
 * order_type 缺省 service（**service 走单品参数校验**：item_id/item_num/mobile 必填）；normal 等走购物车/离线 items。
 */
@Schema(name = "OrdersFrontFreightFeeBody", description = "结算预览入参（query/body 等价合并，body 优先；键集随 order_type 分支）")
public class OrdersFrontFreightFeeBodyDoc {

	@Schema(description = "订单类型 slug（缺省 service；normal/service/bargain/normal_bargain/normal_seckill/service_seckill/normal_drug/normal_shopguide/normal_pointsmall/normal_excard/normal_community/normal_shopadmin/normal_employee_purchase/normal_groups/service_groups/groups；supplier_order/membercard 路由存在但 mapper 拒绝 → 422 无此类型订单！）",
			example = "normal", defaultValue = "service")
	public String order_type;

	@Schema(description = "支付方式（缺省 wxpay；point=积分全额抵扣校验；deposit=余额校验（预览链不含）；offline/offline_pay=自动取消 365 天）", example = "wxpay", defaultValue = "wxpay")
	public String pay_type;

	@Schema(description = "收件方式（空/logistics/ziti/dada/merchant 有效；其他 → 422 请选择正确的配送方式；logistics 计运费需收件地址；ziti 自提免运费〔物流行除外〕；merchant 同城自配 deliveryTimeList）", example = "logistics")
	public String receipt_type;

	@Schema(description = "店铺 ID（宽松 Long；非 0 时白名单校验，非本店会员 → 422 非本店铺会员无法下单；normal 购物车按此过滤）", example = "9")
	public Object distributor_id;

	@Schema(description = "购物车类型（normal：缺省有 items → offline，否则 cart；fastbuy=Redis 立即购买；offline=items 直算）", example = "cart")
	public String cart_type;

	@Schema(description = "离线/直购商品行数组（元素 {item_id,num[,activity_id,activity_type,items_id,price,total_fee,is_logistics,is_medicine,is_prescription]}；normal_groups 缺省读 Redis fastbuy）")
	public List<OrdersFrontFreightFeeItemDoc> items;

	@Schema(description = "SKU ID（**order_type=service 必填** >0；其他类型单品校验兜底）", example = "1001")
	public Object item_id;

	@Schema(description = "数量（**order_type=service 必填**整数 ≥1；非整 → 422 商品数量必须为整数；<1 → 商品数量最少为1）", example = "2")
	public Object item_num;

	@Schema(description = "不使用优惠券（缺省 0；≠0 跳过自动选券）", example = "0")
	public Object not_use_coupon;

	@Schema(description = "指定券码（coupon_discount；非空非 0 时精确选券，不可用静默回 \"0\"）", example = "CP001")
	public String coupon_discount;

	@Schema(description = "使用积分数（宽松 Int 缺省 0；>0 触发积分抵扣（不足/超限 → 422）；pay_type=point 未传时强制 max_point）", example = "0")
	public Object point_use;

	@Schema(description = "跨境标记（缺省 0；=1 时 identity_id 必须身份证号格式，否则嵌入 400 身份证格式错误；od 加 identity_id/identity_name/type=1）", example = "0")
	public Object iscrossborder;

	@Schema(description = "跨境实名身份证号（iscrossborder=1 必填；18 位身份证正则）", example = "310101199001011234")
	public String identity_id;

	@Schema(description = "跨境实名姓名（iscrossborder=1 透传，缺省空串）", example = "张三")
	public String identity_name;

	@Schema(description = "大屏标记（缺省 0；透传购物车查询）", example = "0")
	public Object isShopScreen;

	@Schema(description = "无店铺标记（缺省 0；真值时 normal 购物车强制 shop_id=0 平台行）", example = "0")
	public Object isNostores;

	@Schema(description = "设备标记（透传购物车；pc 跳过限时特惠/加价购挂载）", example = "h5")
	public String user_device;

	@Schema(description = "语言标签（积分规则 name 多语言；缺省 zh-CN）", example = "zh-CN")
	public String country_code;

	@Schema(description = "订单备注（透传 od.remark）", example = "")
	public String remark;

	@Schema(description = "收件人姓名（logistics/ziti 透传 od）", example = "张三")
	public String receiver_name;

	@Schema(description = "收件人手机号（logistics/ziti 透传 od）", example = "13800000000")
	public String receiver_mobile;

	@Schema(description = "收件人邮编（logistics 透传；运费模板匹配）", example = "200000")
	public String receiver_zip;

	@Schema(description = "收件人省（logistics 必填运费地区；不配送 → 422 该地区不进行配送，如有疑问请联系商家）", example = "上海市")
	public String receiver_state;

	@Schema(description = "收件人市（logistics 运费地区）", example = "上海市")
	public String receiver_city;

	@Schema(description = "收件人区（logistics 运费地区）", example = "黄浦区")
	public String receiver_district;

	@Schema(description = "收件人详细地址（logistics 透传）", example = "示例路1号")
	public String receiver_address;

	@Schema(description = "拼团活动 ID（**order_type=normal_groups 必填** >0，否则 422 拼团id必填；活动/库存/次数校验链）", example = "5")
	public Object bargain_id;

	@Schema(description = "员工购企业 ID（**order_type=normal_employee_purchase** 购物车与活动校验）", example = "1")
	public Object enterprise_id;

	@Schema(description = "活动 ID（员工购活动校验；组合商品等场景透传）", example = "12")
	public Object activity_id;

	@Schema(description = "推荐加购行（JSON 数组或数组字符串 [{item_id,num}]；仅 7 种 normal_* slug 支持；关联/可售校验失败 → 嵌入 400）",
			example = "[{\"item_id\":1002,\"num\":1}]")
	public Object recommend_item_id;

	@Schema(description = "订单来源（缺省 member 透传 od.order_source）", example = "member")
	public String order_source;

	@Schema(description = "促销标记（缺省 normal；非 wxappOnlineNormal 分支透传 od.promotion）", example = "normal")
	public String promotion;

	@Schema(description = "来源渠道（od.source_from 原样透传；本端点不自动解析）", example = "h5")
	public Object source_from;

	@Schema(description = "聊天 ID（宽松 Int 缺省 0 透传 od.chat_id）", example = "0")
	public Object chat_id;

	@Schema(description = "自配时间（宽松 Int 缺省 0 透传 od.self_delivery_time）", example = "0")
	public Object self_delivery_time;

	@Schema(description = "支付渠道（透传 od.pay_channel；enrichment 空时回退 pay_type）", example = "wxpay")
	public String pay_channel;

	@Schema(description = "匿名公司 ID（仅 claims 与属性全缺时回退读取；正 Long）", example = "38")
	public Object company_id;

	@Schema(name = "OrdersFrontFreightFeeItem", description = "结算商品行（item_id/num 核心；其余键条件透传）")
	public static class OrdersFrontFreightFeeItemDoc {

		@Schema(description = "SKU ID（>0；无效行跳过）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
		public Object item_id;

		@Schema(description = "数量（宽松 Long 缺省 1，钳位 Int）", example = "2")
		public Object num;

		@Schema(description = "活动 ID（可选；购物车行优先）", example = "0")
		public Object activity_id;

		@Schema(description = "活动类型（可选缺省 normal；package=组合商品）", example = "normal")
		public String activity_type;

		@Schema(description = "组合商品子 SKU ID（逗号串/数组；package 时拆子行）", example = "1002,1003")
		public Object items_id;

		@Schema(description = "推荐行单价（分；仅 recommend 合并行有价直购）", example = "1000")
		public Object price;

		@Schema(description = "推荐行应付（分；仅 recommend 合并行）", example = "1000")
		public Object total_fee;

		@Schema(description = "是否物流行（宽松 Boolean；拆 logistics_items）", example = "false")
		public Object is_logistics;

		@Schema(description = "是否药品（drug 购物车行透传）", example = "0")
		public Object is_medicine;

		@Schema(description = "是否处方药（drug 购物车行透传）", example = "0")
		public Object is_prescription;
	}
}