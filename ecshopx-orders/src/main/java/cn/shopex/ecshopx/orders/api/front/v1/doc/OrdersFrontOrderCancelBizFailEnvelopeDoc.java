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
 * 仅 OpenAPI 文档；H5 取消订单业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（证据文件:符号）：
 * 订单号为{N}的订单不存在（WxappOrderCancelService assoc 查无 / FullCancel normalOrder 查无 / PartialCancel order 查无）；
 * 只能取消自己开团的订单（chief_id 非法/订单查无〔「订单不存在」〕/rel 查无/chief 不符）；订单数据异常（非本人非团长）；
 * 实体类订单才能取消订单！（assoc.order_type≠normal）；拼团订单完成之前不允许取消订单！（WAIT_GROUPS_SUCCESS+groups）；
 * 【整单取消 FullCancel】订单已取消 / 订单状态已不能申请取消 / 已发货订单不能取消 / 订单已审核成功，不能取消 /
 * 骑手已取货，订单不能取消 / 取消原因必选，（已支付且原因空）/ 不能重复取消订单 / 订单取消失败！；
 * 【部分取消 PartialCancel】订单状态不能申请取消（非 PAYED）/ 非部分发货订单不能取消（非 PARTAIL）/
 * 订单已审核成功，不能取消 / 没有可退款商品 / 支付信息未找到！/ 查询订单明细错误 / 售后单数据异常 /
 * 售后{N}已处理，无需审核 / 售后类型不支持自动审核 / 请填写退款金额并且大于等于0！/ 退款金额不能大于应退金额！/
 * 退款积分不能大于应退积分！/ 退款运费不能大于应退运费！（auto_aftersales 自动审核链）。
 */
@Schema(
		name = "OrdersFrontOrderCancelBizFailEnvelope",
		description = "取消订单业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontOrderCancelBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOrderCancelBizFailDataDoc data;

	@Schema(name = "OrdersFrontOrderCancelBizFailData")
	public static class OrdersFrontOrderCancelBizFailDataDoc {

		@Schema(description = "错误文案（gate/整单/部分三段，见类注释）", example = "已发货订单不能取消")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}