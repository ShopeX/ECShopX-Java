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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除卡券业务失败包装信封（**HTTP 仍 200**）。
 * 证据：ResourceException 不在专属 Advice 处理范围（仅 BadRequest），经 {@code GlobalExceptionHandler}
 * 类级 @DingoResponse(resource=DINGO) 分支 → {"data":{message,status_code:422}}（无嵌入码时缺省 422，无真实 422）。
 * 本端点唯一业务失败文案：删除优惠券失败,已有会员领取（user_discount 计数>0）。
 * 参数校验失败（删除卡券出错. + errors）走专属 Advice 形态（见 DiscountCardDeleteValidationFail）。不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "DiscountCardDeleteBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code=422；全局 Dingo resource=DINGO）")
public class DiscountCardDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public DiscountCardDeleteBizFailDataDoc data;

	@Schema(name = "DiscountCardDeleteBizFailData")
	public static class DiscountCardDeleteBizFailDataDoc {

		@Schema(description = "错误文案：删除优惠券失败,已有会员领取", example = "删除优惠券失败,已有会员领取")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}