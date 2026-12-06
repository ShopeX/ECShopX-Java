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
 * 仅 OpenAPI 文档；H5 导购 UV 成功信封（标准 ApiResult，front MembersController.salespersonUniqueVisito）。
 * 证据：{@code WxappSalespersonUniqueVisitoService.salespersonUniqueVisito}——营销中心签名 POST
 * salesperson.unique.visito（payload gu_user_id/unionid）；**客户端任何失败（配置缺失/网络/非 200）均返回空 Map 不抛错**，
 * 控制器恒 data={status:true}（1 键 Boolean）。
 * 副作用：第三方营销中心调用（同步，失败静默）；无写库。
 */
@Schema(name = "MembersFrontSalespersonUvSuccessEnvelope")
public class MembersFrontSalespersonUvSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "上报结果（恒 1 键）")
	public MembersFrontSalespersonUvDataDoc data;

	@Schema(name = "MembersFrontSalespersonUvData")
	public static class MembersFrontSalespersonUvDataDoc {

		@Schema(description = "恒 true（第三方失败静默，不影响响应）", example = "true")
		public Boolean status;
	}
}
