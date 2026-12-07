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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；share_id 参数**参数错误**信封（**HTTP 仍 200**，方法级 {@code badRequest = DINGO_400}
 * → {@code {"data":{message,status_code:400}}}，无 code 键）。
 *
 * <p>唯一可证文案：**参数错误** —— share_id 缺省/空白/**字面 "0"**（该校验先于 company 解析）。
 */
@Schema(
		name = "WechatFrontGetByShareIdBadRequestEnvelope",
		description = "share_id 参数错误信封（HTTP 200，data.status_code=400）")
public class WechatFrontGetByShareIdBadRequestEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatFrontGetByShareIdBadRequestDataDoc data;

	@Schema(name = "WechatFrontGetByShareIdBadRequestData")
	public static class WechatFrontGetByShareIdBadRequestDataDoc {

		@Schema(description = "错误文案，固定「参数错误」", example = "参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}
