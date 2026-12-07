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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；粉丝统计**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**会员id不能为空！** —— claims 无有效 user_id，或解析后的主体 ID ≤0。
 *
 * <p>query user_id 非法/为 "0" **不报错**，回落 JWT 会员。
 */
@Schema(
		name = "WsugcFrontFollowerStatBizFailEnvelope",
		description = "粉丝统计业务失败信封（HTTP 200，data.status_code=422）")
public class WsugcFrontFollowerStatBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WsugcFrontFollowerStatBizFailDataDoc data;

	@Schema(name = "WsugcFrontFollowerStatBizFailData")
	public static class WsugcFrontFollowerStatBizFailDataDoc {

		@Schema(description = "错误文案，固定「会员id不能为空！」", example = "会员id不能为空！")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
