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
 * 仅 OpenAPI 文档；H5 创建订单（order_new，仅建单不拉起支付）请求体（@FlexibleBody Map；
 * query 与 body 合并后 **body 同名键覆盖 query**；JSON / form-urlencoded / multipart 三通道等价）。
 * 证据链：WxappOrderController.createNewOrder（@FrontNoAuth；company 三级回退 claims → H5_COMPANY_ID → query，
 * 全缺 → 真实 401；user_id 缺省 0 匿名）→ WxappOrderParamMergeSupport.applyDefaultsAndAuthForOrderNew →
 * WxappOrderCreateService.createNewOrder → registry.create（**落库**，创单校验链同 /order）。
 * 与 /order 差异：**pay_type 缺省空串**（非 wxpay）；order_type 键缺失/null 才缺省 service（空串保留 → 422 无此类型订单！）；
 * 不处理 epidemic_register_info；promoter_user_id 显式读取归一；
 * **仅请求 pay_type=point 且 total_fee=0 且非处方单时自动积分支付**（paypal 直接返回支付结果），否则恒 5 键订单摘要。
 */
@Schema(name = "OrdersFrontOrderNewBody", description = "创建订单入参（query/body 等价合并，body 优先；创单键同 /order，无疫情登记/支付通道拉起）")
public class OrdersFrontOrderNewBodyDoc {

	@Schema(description = "订单类型 slug（键缺失/null 缺省 service；**空串保留** → 422 无此类型订单！；17 slug 同 /order）",
			example = "normal", defaultValue = "service")
	public String order_type;

	@Schema(description = "支付方式（**缺省空串**（仅建单）；显式 point 且总额 0 非处方 → 自动积分支付；其他值仅落库订单 pay_type，支付走 /wxapp/payment）", example = "")
	public String pay_type;

	@Schema(description = "支付渠道（透传订单；自动支付时透传 data.pay_channel）", example = "wx_lite")
	public String pay_channel;

	@Schema(description = "收件方式（缺省 logistics；空/logistics/ziti/dada/merchant；normal/normal_pointsmall 收件人校验）",
			example = "logistics", defaultValue = "logistics")
	public String receipt_type;

	@Schema(description = "店铺 ID（非 0 白名单校验 → 422 非本店铺会员无法下单）", example = "9")
	public Object distributor_id;

	@Schema(description = "购物车类型（normal：缺省有 items → offline，否则 cart；fastbuy=Redis）", example = "cart")
	public String cart_type;

	@Schema(description = "商品行数组（结构同 OrdersFrontFreightFeeItem）")
	public List<OrdersFrontFreightFeeBodyDoc.OrdersFrontFreightFeeItemDoc> items;

	@Schema(description = "SKU ID（order_type=service 必填 >0）", example = "1001")
	public Object item_id;

	@Schema(description = "数量（order_type=service 必填整数 ≥1）", example = "2")
	public Object item_num;

	@Schema(description = "不使用优惠券（缺省 0）", example = "0")
	public Object not_use_coupon;

	@Schema(description = "指定券码", example = "CP001")
	public String coupon_discount;

	@Schema(description = "使用积分数（宽松 Int 缺省 0）", example = "0")
	public Object point_use;

	@Schema(description = "跨境标记（缺省 0；=1 identity_id 身份证校验）", example = "0")
	public Object iscrossborder;

	@Schema(description = "跨境身份证号（iscrossborder=1 必填 18 位）", example = "310101199001011234")
	public String identity_id;

	@Schema(description = "跨境姓名（iscrossborder=1 透传）", example = "张三")
	public String identity_name;

	@Schema(description = "大屏标记（缺省 0）", example = "0")
	public Object isShopScreen;

	@Schema(description = "无店铺标记（缺省 0）", example = "0")
	public Object isNostores;

	@Schema(description = "设备标记（pc 跳过限时特惠/加价购挂载）", example = "h5")
	public String user_device;

	@Schema(description = "语言标签（缺省 zh-CN）", example = "zh-CN")
	public String country_code;

	@Schema(description = "订单备注", example = "")
	public String remark;

	@Schema(description = "收件人姓名（normal/normal_pointsmall logistics/dada/merchant 必填中文名）", example = "张三")
	public String receiver_name;

	@Schema(description = "收件人手机号（必填 1 开头 11 位）", example = "13800000000")
	public String receiver_mobile;

	@Schema(description = "收件人邮编（非 6 位数字自动置 000000）", example = "200000")
	public String receiver_zip;

	@Schema(description = "收件人省（必填中文名）", example = "上海市")
	public String receiver_state;

	@Schema(description = "收件人市（必填中文名）", example = "上海市")
	public String receiver_city;

	@Schema(description = "收件人区（必填中文名）", example = "黄浦区")
	public String receiver_district;

	@Schema(description = "收件人详细地址（必填非空；logistics 禁 emoji）", example = "示例路1号")
	public String receiver_address;

	@Schema(description = "拼团活动 ID（normal_groups 必填 >0）", example = "5")
	public Object bargain_id;

	@Schema(description = "员工购企业 ID（normal_employee_purchase）", example = "1")
	public Object enterprise_id;

	@Schema(description = "活动 ID（员工购/组合商品）", example = "12")
	public Object activity_id;

	@Schema(description = "推荐加购行（[{item_id,num}]）", example = "[{\"item_id\":1002,\"num\":1}]")
	public Object recommend_item_id;

	@Schema(description = "订单来源（缺省 member）", example = "member")
	public String order_source;

	@Schema(description = "促销标记（缺省 normal）", example = "normal")
	public String promotion;

	@Schema(description = "聊天 ID（宽松 Int 缺省 0）", example = "0")
	public Object chat_id;

	@Schema(description = "自配时间（宽松 Int 缺省 0）", example = "0")
	public Object self_delivery_time;

	@Schema(description = "改价对象（Map；运费负/超原价 → 422）", example = "{\"freight_fee\":0}")
	public Object markdown;

	@Schema(description = "企业微信客服 userid（解析 salesman_id；否则缺省 0）", example = "")
	public String work_userid;

	@Schema(description = "推广人会员 ID（键存在时宽松 Long 归一透传）", example = "0")
	public Object promoter_user_id;

	@Schema(description = "支付回跳 URL（自动支付时透传）", example = "https://h5.example.com/pay/result")
	public String return_url;

	@Schema(description = "会员卡等级 ID（order_type=membercard；回退 grade_id）", example = "1")
	public Object vip_grade_id;

	@Schema(description = "会员卡价格档名（order_type=membercard；回退 name/card_type）", example = "month")
	public String card_type_name;

	@Schema(description = "匿名公司 ID（仅 claims 与属性全缺时回退读取；正 Long）", example = "38")
	public Object company_id;
}