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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置会员注册项成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status",Boolean.TRUE))}，
 * MembersController.setMemberRegItems:224）。data 恒 1 键 status（布尔，固定 true）。
 * 证据：{@code AdminMemberRegisterSettingService.setMemberRegItems}（:153-176）——content 有效 → 协议分支
 * （Redis memberRegAgreementSetting + 协议 Redis hash + protocol_update_log digest 去重写入）；
 * 否则 Redis SET memberRegSetting:{sha1(companyId)} = {registerSettingStatus, setting 归一化}。
 * 本方法无 BadRequest/Resource 路径（无 422 形态）；JSON 序列化失败 → UncheckedIOException → 真实 500。
 * @Activated(routeAlias="member.register.set")。
 */
@Schema(name = "MembersMemberRegSetSuccessEnvelope")
public class MembersMemberRegSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置结果（恒 1 键）")
	public MembersMemberRegSetDataDoc data;

	@Schema(name = "MembersMemberRegSetData")
	public static class MembersMemberRegSetDataDoc {

		@Schema(description = "设置状态（固定布尔 true）", example = "true")
		public Boolean status;
	}
}