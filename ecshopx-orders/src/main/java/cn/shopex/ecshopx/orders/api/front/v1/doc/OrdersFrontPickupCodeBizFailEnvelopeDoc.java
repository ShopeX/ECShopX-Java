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
 * 仅 OpenAPI 文档；H5 提货码业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（控制器 / WxappOrderPickupCodeService）：
 * 还未授权，请授权手机号！（claims.user_id≤0）；无此类型订单！（非 normal 实体管线）；商家未开启订单提货码（配置关/community 单）；
 * 订单号为{N}的订单不存在（bundle 失败/orderInfo 空/normal 查无）；订单不在待核销状态，无法获取提货码！（非 PAYED+PENDING）；
 * 未查询到提货人联系手机！（mobile 空白）；发送过于频繁，请 {N} 秒后再试（Redis TTL>240s）。
 * **嵌入 400**：订单号必填/此订单不存在！（BadRequestException，见 Param400 信封）；
 * **嵌入 403**：操作失败（非本人，ForbiddenException，见 Forbidden403 信封）。
 */
@Schema(
		name = "OrdersFrontPickupCodeBizFailEnvelope",
		description = "提货码业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontPickupCodeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontPickupCodeBizFailDataDoc data;

	@Schema(name = "OrdersFrontPickupCodeBizFailData")
	public static class OrdersFrontPickupCodeBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 7 条）", example = "订单不在待核销状态，无法获取提货码！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}