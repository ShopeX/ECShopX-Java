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
 * 仅 OpenAPI 文档；H5 核销码业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 唯一可证文案（RightsFrontWxappGetRightsCodeService）：无权访问该权益 ——
 * selectById 查无 或 company 不符/claims.user_id≤0/非本人（ECX-10924 归属门禁）。
 * path 校验抛 BadRequestException(msg, **422**)：获取核销码出错（空白/非 Long/<1，嵌入码覆写 422，与本信封同形）。
 */
@Schema(
		name = "OrdersFrontRightsCodeBizFailEnvelope",
		description = "核销码业务失败信封（HTTP 200，data.status_code=422；含 path 校验嵌入 422 覆写形态）")
public class OrdersFrontRightsCodeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontRightsCodeBizFailDataDoc data;

	@Schema(name = "OrdersFrontRightsCodeBizFailData")
	public static class OrdersFrontRightsCodeBizFailDataDoc {

		@Schema(description = "错误文案（无权访问该权益 / 获取核销码出错）", example = "无权访问该权益")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200；path 校验 BadRequest 亦覆写 422）", example = "422")
		public Integer status_code;
	}
}