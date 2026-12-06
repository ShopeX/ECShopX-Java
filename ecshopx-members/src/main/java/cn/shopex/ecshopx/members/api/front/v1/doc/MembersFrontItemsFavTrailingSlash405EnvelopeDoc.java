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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 收藏商品尾斜杠路径拒绝信封（**HTTP 仍 200**，front MembersController.addItemsFavTrailingSlash）。
 * 证据：方法体恒 {@code throw new ResourceException("405 Method Not Allowed", 405)} →
 * MembersFrontV1ExceptionAdvice → {"data":{message:"405 Method Not Allowed",status_code:405}}。
 * **无任何成功分支**；正确路径为 POST /wxapp/member/collect/item/{item_id}。
 */
@Schema(
		name = "MembersFrontItemsFavTrailingSlash405Envelope",
		description = "尾斜杠路径拒绝信封（HTTP 200，data.status_code=405，恒失败）")
public class MembersFrontItemsFavTrailingSlash405EnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontItemsFavTrailingSlash405DataDoc data;

	@Schema(name = "MembersFrontItemsFavTrailingSlash405Data")
	public static class MembersFrontItemsFavTrailingSlash405DataDoc {

		@Schema(description = "错误文案，固定 405 Method Not Allowed", example = "405 Method Not Allowed")
		public String message;

		@Schema(description = "嵌入状态码，固定 405（HTTP 仍为 200）", example = "405")
		public Integer status_code;
	}
}
