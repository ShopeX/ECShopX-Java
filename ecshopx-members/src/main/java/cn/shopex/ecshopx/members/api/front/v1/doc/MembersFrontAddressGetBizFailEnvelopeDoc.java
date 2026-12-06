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
 * 仅 OpenAPI 文档；H5 地址详情参数失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422）。
 * 证据：{@code MembersController.getAddress}——path 空白/负数/非整数 → 「查询地址详情出错.」
 * （fieldErrors address_id 携带但通用 handler 不展开，响应无 errors 键）。
 */
@Schema(name = "MembersFrontAddressGetBizFailEnvelope", description = "地址详情参数失败（HTTP 200，data.status_code=422；无 errors 键）")
public class MembersFrontAddressGetBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontAddressGetBizFailDataDoc data;

	@Schema(name = "MembersFrontAddressGetBizFailData")
	public static class MembersFrontAddressGetBizFailDataDoc {

		@Schema(description = "错误文案，固定：查询地址详情出错.", example = "查询地址详情出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
