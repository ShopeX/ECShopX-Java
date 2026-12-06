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
 * 仅 OpenAPI 文档；H5 更新手机业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 WxappMemberMobileChangeService.updateMemberMobile，按校验顺序）：
 * 手机号每30天只可修改一次（Redis 冷却键存在）；请输入合法的手机号（new_mobile 非 ^1[3456789][0-9]{9}$）；
 * 短信验证码错误（member-update:company{id}:{new_mobile} Redis 精确匹配，双 null 也相等——但格式校验先行）；
 * 更新的用户不存在！（会员行缺失/更新 0 行/重读为空）；用户手机号已经存在（新号加密后查重命中，**含本人同号**）。
 * 鉴权失败 → 真实 401/403（MembersFrontUnauthorizedDingoEnvelope / MembersFrontDisabled403Envelope）。
 */
@Schema(
		name = "MembersFrontMobileUpdateBizFailEnvelope",
		description = "更新手机业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontMobileUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontMobileUpdateBizFailDataDoc data;

	@Schema(name = "MembersFrontMobileUpdateBizFailData")
	public static class MembersFrontMobileUpdateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 5 条）", example = "手机号每30天只可修改一次")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
