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
 * 仅 OpenAPI 文档；H5 创建订单（order_new）业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 文案=创单段全量（同 OrdersFrontOrderCreateBizFailEnvelope 创单段：无此类型订单！〔含 order_type 空串〕/
 * 非本店铺会员无法下单 / needParams 4 条 / service 单品 5 条 / 购物车为空 / itemCheck 11 条 / 店铺 2 条 /
 * 购物车商品已变更 / 运费地区 / 积分抵扣 6 条 / 拼团 12 条 / 员工购 9 条 / 会员卡 3 条 / 收件人 7 条 / emoji / 改价 2 条 / 余额不足）+
 * 自动支付分支支付段（积分不足/支付失败/不支持支付服务，请联系商家）。
 * 本端点不处理 epidemic_register_info（相关 400 文案不可达）。
 */
@Schema(
		name = "OrdersFrontOrderNewBizFailEnvelope",
		description = "创建订单业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontOrderNewBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOrderNewBizFailDataDoc data;

	@Schema(name = "OrdersFrontOrderNewBizFailData")
	public static class OrdersFrontOrderNewBizFailDataDoc {

		@Schema(description = "错误文案（创单段/自动支付段，见类注释）", example = "无此类型订单！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}