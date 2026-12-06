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

/**
 * 仅 OpenAPI 文档；H5 运费优惠信息业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键；文案经 MessageSource i18n 的注明默认中文）。
 * 可证文案（证据文件:符号）：
 * 无此类型订单！（WxappOrderTypeRegistry/OrderTypeSlugMapper：未知 slug；supplier_order 路由存在但 mapper 拒绝）；
 * 非本店铺会员无法下单（WxappOrderFreightFeeService：distributor_id 白名单校验）；
 * 企业id必填 / 用户id必填 / 请选择正确的配送方式 / 拼团id必填（OrderCreateNeedParamsPortImpl.validate）；
 * 商品id必填 / 商品数量必填 / 商品数量必须为整数 / 商品数量最少为1 / 手机号必填（WxappPhysicalNormalOrderCreateSupport.validateServiceOrderNeedParams，order_type=service）；
 * 购物车为空 / 购物车商品为空（OrderCheckoutCartPortImpl 各 fill 分支）；
 * 单次购买商品种类不能超过100种 / 购买商品无效，请重新结算 / 部分商品无效，请重新结算 / 商品失效，请重新计算 / 部分商品失效，请重新计算 /
 * 商品{0}已下架 / 单次订单供应商数量不能超过10个 / 商品数量需大于0 / 商品数量与规格不一致，请重新计算 / 部分店铺商品无效，请重新计算（OrderCreateItemCheckPortImpl）；
 * 店铺不存在或已失效 / 该门店不支持自提（OrderCreateDistributorCheckPortImpl）；
 * 购物车商品已变更（OrderCreateFormatDataPortImpl，i18n goods.order.cart_items_changed）；
 * 该地区不进行配送，如有疑问请联系商家（NormalOrderShippingFreightCountService）；
 * 当前{积分名}不足以支付本次订单费用! / 本单不能使用{积分名}（NormalOrderCheckoutPointDeductService）；
 * {积分名}抵扣不适用当前订单金额 / {积分名}不足 / 超出本单可用{积分名}抵扣（NormalOrderPointDeductionApplyService/UpvaluationDeductionService）；
 * 拼团系列：该活动不存在 / 拼团商品已售完，期待您的下次参与 / 拼团活动已过期，期待您的下次参与 / 拼团次数已达上限 / 该规格未参与拼团 /
 * 拼团库存不足 / 商品库存不足 / 拼团活动已结束，记得下次及时参团哦～ / 该拼团已成功，无法参团！/ 您已拼团，请到我的拼团查看 / 您已拼团，请到未支付订单支付
 * （PromotionGroupsActivityCheckCreateGroupOrderService，normal_groups）；
 * 员工购系列：企业不参与该活动 / 活动不存在 / 活动已取消 / 活动已暂停 / 预充点数活动不支持亲友购 / 预充点数不足 /
 * 会员信息不存在 / 口令企业配置不存在 / 该企业在本活动下的参与名额已满（EmployeePurchase* 链，normal_employee_purchase；
 * 商品已下架/超过活动限额/超过个人口令通道额度在预览态写 extraTips 不抛错，isCheck=true 才抛）；
 * 会员卡系列：没有该会员卡 / 已购买更高等级会员卡 / 购买失败（VipGradeOrderBuyCreateService，order_type=membercard）。
 */
@Schema(
		name = "OrdersFrontFreightFeeBizFailEnvelope",
		description = "运费优惠信息业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontFreightFeeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontFreightFeeBizFailDataDoc data;

	@Schema(name = "OrdersFrontFreightFeeBizFailData")
	public static class OrdersFrontFreightFeeBizFailDataDoc {

		@Schema(description = "错误文案（见类注释按分支列举）", example = "购物车为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}