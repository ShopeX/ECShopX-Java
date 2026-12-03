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
 * 仅 OpenAPI 文档；购物车结算请求体（{@code NormalOrderController.checkout} + NormalOrderAdminCreateUserOrderParamBuilder.build）。
 * @FlexibleBody(required=false) Map 双通道：query/form 全量合并 + body 覆盖（**body 优先**）。
 * **items 不从请求读取**——OrderCheckoutCartPortImpl.fillItemsFromOperatorCart 从操作员购物车（is_checked 且 num>0）重建。
 * 仅下列键被 paramBuilder 复制进 state.params 生效；iscrossborder/identity_id/chat_id/self_delivery_time/isShopScreen/pay_channel
 * 虽在下游被读取但 paramBuilder 不复制 → 恒缺省（chat_id/self_delivery_time/is_shopscreen=0、pay_channel=null、跨境分支不可达）。
 * user_id 空/非整数 → 0（游客）；整数溢出 → 422「user_id 超出范围」；>0 会员查无 → 422「会员信息有误」。
 * markdown 键存在且非 null 时先校验（ShopadminNormalOrderMarkdownValidator）再应用（NormalOrderMarkdownApplyService）。
 */
@Schema(name = "OrdersCheckoutBody")
public class OrdersCheckoutBodyDoc {

	@Schema(description = "会员用户 ID（可选；空/非整数 → 0 游客；>0 须存在会员否则 422「会员信息有误」；整数溢出 → 422「user_id 超出范围」）", example = "1")
	public Object user_id;

	@Schema(description = "购物车类型（可选；缺省 cart；fastbuy → receipt_type=logistics + is_logistics=true + uses_platform_item_stock=1；其余 → ziti）", example = "cart")
	public Object cart_type;

	@Schema(description = "支付方式（可选；缺省 pos；point 纯积分〔须全额抵扣规则否则 422〕/deposit 余额/offline 离线等；积分全额抵扣后强制改写 point）", example = "pos")
	public Object pay_type;

	@Schema(description = "不使用优惠券（可选；缺省 0；非 0 跳过优惠券自动选择）", example = "0")
	public Object not_use_coupon;

	@Schema(description = "指定优惠券码（可选；缺省 \"0\" 自动选最优；非 0 指定券码，不可用回落 \"0\"）", example = "0")
	public Object coupon_discount;

	@Schema(description = "使用积分数（可选；缺省 \"0\"；pay_type=point 时缺省取 max_point；手动输入优先于自动上限）", example = "0")
	public Object point_use;

	@Schema(description = "订单备注（可选；缺省空串）", example = "")
	public Object remark;

	@Schema(description = "店铺 ID（可选；非负整数宽松解析；>0 校验店铺四态可买否则 422「店铺不存在或已失效」；ziti 须门店支持自提否则 422「该门店不支持自提」）", example = "0")
	public Object distributor_id;

	@Schema(description = "收件人姓名（可选；键存在才透传）", example = "张三")
	public Object receiver_name;

	@Schema(description = "收件人手机号（可选；键存在才透传）", example = "13800000000")
	public Object receiver_mobile;

	@Schema(description = "收件人邮编（可选；键存在才透传）", example = "200000")
	public Object receiver_zip;

	@Schema(description = "收件人省（可选；键存在才透传）", example = "上海市")
	public Object receiver_state;

	@Schema(description = "收件人市（可选；键存在才透传）", example = "上海市")
	public Object receiver_city;

	@Schema(description = "收件人区（可选；键存在才透传）", example = "黄浦区")
	public Object receiver_district;

	@Schema(description = "收件人详细地址（可选；键存在才透传）", example = "示例路 1 号")
	public Object receiver_address;

	@Schema(description = "改价参数（可选；Map；键存在且非 null 时校验+应用，见 OrdersCheckoutMarkdown）")
	public OrdersCheckoutMarkdownDoc markdown;

	@Schema(description = "语言标签（可选；缺省 zh-CN；本端点仅透传，多语言覆盖在其它环节）", example = "zh-CN")
	public Object country_code;
}