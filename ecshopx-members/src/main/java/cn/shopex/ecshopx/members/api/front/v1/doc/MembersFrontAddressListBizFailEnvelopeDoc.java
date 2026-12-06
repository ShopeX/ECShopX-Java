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
 * 仅 OpenAPI 文档；H5 地址列表越权失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422）。
 * 证据：{@code MembersController.resolveFilterUserIdForAddressList}（ECX-10923）——query 含 promoter_user_id 且其真值
 * （trim 后非空且非 0）且数值=登录者，且 buy_user_id 真值时：buy_user_id 解析正 Long 且 ≠登录者 →
 * ResourceException 无权访问该数据（无 fieldErrors，无 errors 键）。
 */
@Schema(name = "MembersFrontAddressListBizFailEnvelope", description = "地址列表越权（HTTP 200，data.status_code=422）")
public class MembersFrontAddressListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontAddressListBizFailDataDoc data;

	@Schema(name = "MembersFrontAddressListBizFailData")
	public static class MembersFrontAddressListBizFailDataDoc {

		@Schema(description = "错误文案，固定：无权访问该数据", example = "无权访问该数据")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}