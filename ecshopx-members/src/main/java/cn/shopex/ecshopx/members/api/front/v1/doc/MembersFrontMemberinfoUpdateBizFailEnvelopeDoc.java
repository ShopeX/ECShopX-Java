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
 * 仅 OpenAPI 文档；H5 更新会员免校验业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 MemberAccountService.memberInfoUpdate）：
 * 用户不存在（members_info 行缺失）；未查询到更新数据（更新 0 行）。
 * （请填写数据! 分支本端点不可达——控制器恒传非 null Map。）
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontMemberinfoUpdateBizFailEnvelope",
		description = "更新会员免校验业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontMemberinfoUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontMemberinfoUpdateBizFailDataDoc data;

	@Schema(name = "MembersFrontMemberinfoUpdateBizFailData")
	public static class MembersFrontMemberinfoUpdateBizFailDataDoc {

		@Schema(description = "错误文案：用户不存在 / 未查询到更新数据", example = "用户不存在")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
