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
 * 仅 OpenAPI 文档；H5 创建订单支付请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据链：WxappOrderController.createOrder → WxappOrderParamMergeSupport.applyDefaultsAndAuth →
 * WxappOrderCreateService.createOrder → WxappOrderTypeRegistry.create（order_type 17 slug 路由）→
 * 各策略 create（全量校验链同结算预览 getFreightFee，**isCheck=true 落库**）→ OrdersPaymentDoPaymentService.doPayment。
 * company_id/user_id/mobile/nickname/appid 三键由 claims 强制覆写；source_from/client_ip 服务端解析（body 传值无效）。
 * order_type 缺省 service；pay_type 缺省 wxpay；receipt_type **缺省 logistics**（normal/normal_pointsmall 收件人姓名/手机号/省市区/地址必填校验）。
 * 创单校验键与 getFreightFee 相同（items/item_id/item_num/receiver_* 收件七键/bargain_id/enterprise_id/activity_id/recommend_item_id/
 * not_use_coupon/coupon_discount/point_use/iscrossborder/identity_id/identity_name/cart_type/distributor_id/user_device/
 * country_code/remark/order_source/promotion/chat_id/self_delivery_time/markdown）。
 */
@Schema(name = "OrdersFrontOrderCreateBody", description = "创建订单支付入参（query/body 等价合并，body 优先；创单键 + 支付通道键）")
public class OrdersFrontOrderCreateBodyDoc {

	@Schema(description = "订单类型 slug（缺省 service；17 slug 同 getFreightFee；membercard 直接创建会员卡订单；supplier_order mapper 拒绝 → 422）",
			example = "normal", defaultValue = "service")
	public String order_type;

	@Schema(description = "支付方式（缺省 wxpay；wxpay/wxpayh5/wxpayjs/wxpaypc/wxpayapp/wxpaypos/alipay/alipayh5/alipaymini/alipaypos/"
			+ "adapay/bspay/hfpay/point/prepaid_point/deposit/pos/offline_pay/paypal/doumen_intl；其他 → 嵌入 400 无此类型支付；"
			+ "purchase_mode=prepaid_point 强制 prepaid_point；现金应付 0 且有积分自动转 point）", example = "wxpay", defaultValue = "wxpay")
	public String pay_type;

	@Schema(description = "支付渠道（adapay **必传**否则嵌入 400；bspay/adapay：wx_lite/wx_pub/wx_qr/alipay/alipay_wap/alipay_qr；透传 trade）", example = "wx_lite")
	public String pay_channel;

	@Schema(description = "收件方式（**缺省 logistics**；空/logistics/ziti/dada/merchant 有效；normal/normal_pointsmall logistics/dada/merchant 时收件人校验必填）",
			example = "logistics", defaultValue = "logistics")
	public String receipt_type;

	@Schema(description = "店铺 ID（宽松 Long；非 0 白名单校验 → 422 非本店铺会员无法下单；distributor_info 按此查）", example = "9")
	public Object distributor_id;

	@Schema(description = "购物车类型（normal：缺省有 items → offline，否则 cart；fastbuy=Redis 立即购买）", example = "cart")
	public String cart_type;

	@Schema(description = "商品行数组（元素 {item_id,num[,activity_id,activity_type,items_id,is_logistics,is_medicine,is_prescription]}；结构同 OrdersFrontFreightFeeItem）")
	public List<OrdersFrontFreightFeeBodyDoc.OrdersFrontFreightFeeItemDoc> items;

	@Schema(description = "SKU ID（order_type=service 必填 >0）", example = "1001")
	public Object item_id;

	@Schema(description = "数量（order_type=service 必填整数 ≥1）", example = "2")
	public Object item_num;

	@Schema(description = "不使用优惠券（缺省 0）", example = "0")
	public Object not_use_coupon;

	@Schema(description = "指定券码（非空非 0 精确选券）", example = "CP001")
	public String coupon_discount;

	@Schema(description = "使用积分数（宽松 Int 缺省 0；pay_type=point 未传强制 max_point）", example = "0")
	public Object point_use;

	@Schema(description = "跨境标记（缺省 0；=1 identity_id 必填身份证格式否则嵌入 400）", example = "0")
	public Object iscrossborder;

	@Schema(description = "跨境身份证号（iscrossborder=1 必填 18 位）", example = "310101199001011234")
	public String identity_id;

	@Schema(description = "跨境姓名（iscrossborder=1 透传）", example = "张三")
	public String identity_name;

	@Schema(description = "大屏标记（缺省 0）", example = "0")
	public Object isShopScreen;

	@Schema(description = "无店铺标记（缺省 0；真值 normal 购物车强制平台行）", example = "0")
	public Object isNostores;

	@Schema(description = "设备标记（pc 跳过限时特惠/加价购挂载）", example = "h5")
	public String user_device;

	@Schema(description = "语言标签（积分规则 name 多语言；缺省 zh-CN）", example = "zh-CN")
	public String country_code;

	@Schema(description = "订单备注（落库 orders.remark）", example = "")
	public String remark;

	@Schema(description = "收件人姓名（normal/normal_pointsmall logistics/dada/merchant 必填中文姓名，否则 422 请填写正确的收货人姓名）", example = "张三")
	public String receiver_name;

	@Schema(description = "收件人手机号（必填 1 开头 11 位，否则 422 请填写联系方式/请填写正确的手机号）", example = "13800000000")
	public String receiver_mobile;

	@Schema(description = "收件人邮编（非 6 位数字自动置 000000）", example = "200000")
	public String receiver_zip;

	@Schema(description = "收件人省（必填中文名，否则 422 请填写正确的省份）", example = "上海市")
	public String receiver_state;

	@Schema(description = "收件人市（必填中文名，否则 422 请填写正确的城市）", example = "上海市")
	public String receiver_city;

	@Schema(description = "收件人区（必填中文名，否则 422 请填写正确的地区）", example = "黄浦区")
	public String receiver_district;

	@Schema(description = "收件人详细地址（必填非空，否则 422 请填写正确的详细地址；logistics 禁 emoji → 422 详细地址不允许有表情符号）", example = "示例路1号")
	public String receiver_address;

	@Schema(description = "拼团活动 ID（normal_groups 必填 >0）", example = "5")
	public Object bargain_id;

	@Schema(description = "员工购企业 ID（normal_employee_purchase）", example = "1")
	public Object enterprise_id;

	@Schema(description = "活动 ID（员工购/组合商品）", example = "12")
	public Object activity_id;

	@Schema(description = "推荐加购行（[{item_id,num}]；7 种 normal_* slug 支持）", example = "[{\"item_id\":1002,\"num\":1}]")
	public Object recommend_item_id;

	@Schema(description = "订单来源（缺省 member）", example = "member")
	public String order_source;

	@Schema(description = "促销标记（缺省 normal）", example = "normal")
	public String promotion;

	@Schema(description = "聊天 ID（宽松 Int 缺省 0）", example = "0")
	public Object chat_id;

	@Schema(description = "自配时间（宽松 Int 缺省 0）", example = "0")
	public Object self_delivery_time;

	@Schema(description = "改价对象（Map {freight_fee?,total_fee?,items?}；运费负 → 422 运费不能为负；超原价 → 422 改价金额不能超过商品原价）",
			example = "{\"freight_fee\":0}")
	public Object markdown;

	@Schema(description = "疫情登记信息（JSON 对象字符串 {name,mobile,cert_id[,temperature,job,symptom,symptom_des,is_risk_area]}；"
			+ "非法 JSON → 嵌入 400 疫情登记信息格式错误；name 必填/mobile 11 位/cert_id 18 位校验；成功后 INSERT 登记行）",
			example = "{\"name\":\"张三\",\"mobile\":\"13800000000\",\"cert_id\":\"310101199001011234\",\"temperature\":\"36.5\"}")
	public Object epidemic_register_info;

	@Schema(description = "企业微信客服 userid（非空时解析绑定 salesman_id；否则 salesman_id 缺省 0）", example = "")
	public String work_userid;

	@Schema(description = "支付完成回跳 URL（alipay/alipayh5 PC/WAP 表单 return_url；透传 data.return_url）", example = "https://h5.example.com/pay/result")
	public String return_url;

	@Schema(description = "会员卡等级 ID（**order_type=membercard**；vip_grade_id 优先回退 grade_id）", example = "1")
	public Object vip_grade_id;

	@Schema(description = "会员卡价格档名（**order_type=membercard**；card_type_name 优先回退 name/card_type；匹配 price_list[].name）", example = "month")
	public String card_type_name;
}