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
 * 仅 OpenAPI 文档；H5 删除地址参数失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422）。
 * 证据：{@code MembersController.deleteAddress}——path 空白 → 「删除地址出错.」+ fieldErrors address_id=[address id 不能为空。]；
 * 负数 → [address id 必须大于等于 1。]；非整数/超 Long → [address id 必须是整数。]。
 * **fieldErrors 随异常携带但通用 GlobalExceptionHandler 不展开 errors 键**（无专属 Advice）——响应仅 {data:{message,status_code:422}}。
 */
@Schema(
		name = "MembersFrontAddressDeleteBizFailEnvelope",
		description = "删除地址参数失败（HTTP 200，data.status_code=422；无 errors 键）")
public class MembersFrontAddressDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontAddressDeleteBizFailDataDoc data;

	@Schema(name = "MembersFrontAddressDeleteBizFailData")
	public static class MembersFrontAddressDeleteBizFailDataDoc {

		@Schema(description = "错误文案，固定：删除地址出错.", example = "删除地址出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}