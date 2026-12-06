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
 * 仅 OpenAPI 文档；H5 拼团订单详情业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（WxappGroupOrderDetailPortImpl.getGroupOrderDetail）：
 * 拼团活动不存在（act_id 缺失/≤0、活动查无/已禁用、活动 company 缺失或与请求 company 不符）；
 * 拼团活动商品无效（活动 goods_id 缺失/≤0）。
 * 鉴权面公开（@FrontNoAuth）：company 三级回退全缺 → 真实 401 Dingo 401001 固定文案。
 */
@Schema(
		name = "OrdersFrontGroupOrderDetailBizFailEnvelope",
		description = "拼团订单详情业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontGroupOrderDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontGroupOrderDetailBizFailDataDoc data;

	@Schema(name = "OrdersFrontGroupOrderDetailBizFailData")
	public static class OrdersFrontGroupOrderDetailBizFailDataDoc {

		@Schema(description = "错误文案（拼团活动不存在 / 拼团活动商品无效）", example = "拼团活动不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}