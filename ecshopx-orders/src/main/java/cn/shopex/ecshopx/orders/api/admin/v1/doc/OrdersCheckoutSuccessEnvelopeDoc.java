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
 * 仅 OpenAPI 文档；购物车结算成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，NormalOrderController.checkout:78）。
 * data 为订单预览 od（见 OrdersCheckoutData，79 固定键 + 20 条件键；items 行见 OrdersCheckoutItemRow）。
 * 编排（NormalOrderAdminCheckoutService.checkout:72-85）：paramBuilder → order_type 断言 → needParams → 操作员购物车重建 items →
 * itemCheck → distributorCheck → format（促销合并/优惠券/定向人群）→ 跨境身份（不可达）→ 积分抵扣 Formatter（条件）→ 改价 → enrichment。
 * **只读预览，不落库**：order_id 仅预生成（NumericIdService），无 INSERT/UPDATE；副作用为 Redis 读（order_cancel_time/积分规则）与营销/库存查询。
 * 失败（HTTP 200 Dingo 422，badRequest=DINGO_422）：无此类型订单！/ 企业id必填 / 用户id必填 / 请选择正确的配送方式 /
 * user_id 超出范围 / 会员信息有误 / 购物车为空 / 单次购买商品种类不能超过100种 / 购买商品无效，请重新结算 / 部分商品无效，请重新结算 /
 * 单次订单供应商数量不能超过10个 / 商品数量需大于0 / 商品数量与规格不一致，请重新计算 / 部分店铺商品无效，请重新计算 /
 * 店铺不存在或已失效 / 该门店不支持自提 / 购物车商品已变更 / {积分名}抵扣未开启 / 当前{积分名}不足以支付本次订单费用! /
 * 本单不能使用{积分名} / 订单使用{积分名}不能低于一{积分名} / 改价参数格式错误 / 确认整单还是按件改价 / 整单改价金额必填 /
 * 按件改价商品ID必填 / 按件改价商品总价和折扣必须设置一个 / 运费不能为负 / 改价金额不能超过商品原价。
 * @Activated(routeAlias="order.checkout") 激活/菜单权限失败 → HTTP 200 {data:{message,status_code:500,code}}（见 OrdersCheckoutActivatedFailEnvelope）。
 */
@Schema(name = "OrdersCheckoutSuccessEnvelope")
public class OrdersCheckoutSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "订单预览（od；79 固定键 + 20 条件键）")
	public OrdersCheckoutDataDoc data;
}