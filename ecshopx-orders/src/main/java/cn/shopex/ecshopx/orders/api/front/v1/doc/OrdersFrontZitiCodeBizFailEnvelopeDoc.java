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
 * 仅 OpenAPI 文档；H5 自提码业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（WxappOrderZitiQrCodeService）：无此类型订单！（order_type 不在 13 类白名单：
 * normal/bargain/normal_bargain/normal_groups/normal_seckill/service_seckill/normal_drug/normal_shopguide/
 * normal_pointsmall/normal_excard/normal_community/normal_shopadmin/normal_employee_purchase）；
 * 订单不存在（提货码镜像开启时 bundle 构建失败含「的订单不存在/参数错误」）。
 * order_id 非数字/查无/非本人不报错（骨架/[] 形态）。
 */
@Schema(
		name = "OrdersFrontZitiCodeBizFailEnvelope",
		description = "自提码业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontZitiCodeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontZitiCodeBizFailDataDoc data;

	@Schema(name = "OrdersFrontZitiCodeBizFailData")
	public static class OrdersFrontZitiCodeBizFailDataDoc {

		@Schema(description = "错误文案（无此类型订单！ / 订单不存在）", example = "无此类型订单！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}