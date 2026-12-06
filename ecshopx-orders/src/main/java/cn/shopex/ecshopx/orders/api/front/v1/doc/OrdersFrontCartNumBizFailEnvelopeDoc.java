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
 * 仅 OpenAPI 文档；H5 改商品数量业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案：
 * 参数错误（WxappUpdateCartNumService.requireTruthyCartId：cart_id null/false/0/≤0/空白/非数字）；
 * 数据错误（行按 cart_id+company+user 未命中，或更新后回读缺失）；
 * num>0 走加购核心（addCartDirect），其全部业务文案可达：提交的购物车数据有误 / 该商品不可购买 /
 * 购物车商品类型不能混合 / 请选择组合商品（子商品）/ 组合商品不存在 / 组合商品信息错误 / 需要规定会员才允许购买 /
 * 商品不存在 / 商品未上架 / 无效商品 / 药品清单只支持处方药 / 库存不足 /
 * 超出药品单次最大可购买数量,最大可购买:N个 / 当前店铺已失效 / 仅限特定会员购买 / 活动商品出错 /
 * 超出限购数量 / 未查询到更新数据 / 购物车数据序列化失败（见 OrdersFrontCartAddBizFailEnvelope 证据链；
 * 本端点 cart_type 固定 cart，fastbuy 分支不可达）。
 */
@Schema(
		name = "OrdersFrontCartNumBizFailEnvelope",
		description = "改商品数量业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontCartNumBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontCartNumBizFailDataDoc data;

	@Schema(name = "OrdersFrontCartNumBizFailData")
	public static class OrdersFrontCartNumBizFailDataDoc {

		@Schema(description = "错误文案（参数错误 / 数据错误 / 加购核心业务文案，见类注释）", example = "数据错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}