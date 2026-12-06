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
 * 仅 OpenAPI 文档；H5 更新会员免校验成功信封（标准 ApiResult，front MembersController.updateMemberNotUseValidationConfig）。
 * 证据：{@code WxappMemberNotUseValidationUpdateService}——memberInfoUpdate → getMemberInfo 重读 →
 * **other_params 空对象形态归一为 []（空数组，本路由特有）**。
 * data=47 键会员行（复用 MembersFrontResetPasswordData：45 基础含 region_mobile + requestFields/datapassRequestFields 恒 []）。
 * 副作用：members_info.username/avatar 更新（**未传 other_params 时重置为 "[]"**）；claims 齐备时 wechat_users 同步。
 */
@Schema(name = "MembersFrontMemberinfoUpdateSuccessEnvelope")
public class MembersFrontMemberinfoUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后会员行（47 键；other_params 空形态归一 []）")
	public MembersFrontResetPasswordDataDoc data;
}
