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
 * 仅 OpenAPI 文档；H5 权益详情业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（RightsFrontWxappGetRightsDetailService）：
 * rights_id={N}的权益不存在（selectById 查无）；获取权益信息有误，请确认权益 ID（company 不符/claims.user_id≤0/非本人，
 * **在解密组装前拒绝**）。
 * 注意：path 校验抛 BadRequestException(msg, **422**)——嵌入码覆写为 422，与本信封同形（文案 获取权益详情出错）。
 */
@Schema(
		name = "OrdersFrontRightsDetailBizFailEnvelope",
		description = "权益详情业务失败信封（HTTP 200，data.status_code=422；含 path 校验嵌入 422 覆写形态）")
public class OrdersFrontRightsDetailBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontRightsDetailBizFailDataDoc data;

	@Schema(name = "OrdersFrontRightsDetailBizFailData")
	public static class OrdersFrontRightsDetailBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 3 条）", example = "获取权益信息有误，请确认权益 ID")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200；path 校验 BadRequest 亦覆写 422）", example = "422")
		public Integer status_code;
	}
}