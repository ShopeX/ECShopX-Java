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
 * 仅 OpenAPI 文档；H5 注册会员成功信封（标准 ApiResult，front MembersController.creatMember）。
 * 证据：{@code WxappMemberCreatMemberFacade.creatMember}——**data 双形态**：
 * ①api_from=h5app 且 auth_type≠wxapp（h5 手机注册）→ 注册后自动登录：成功 data={token:JWT 串}；登录被拒 data={token:false}；
 * ②其余（wxapp/其他 api_from）→ data=注册结果会员行 29 键（toCreatMemberH5ResultMap）。
 * 注册校验失败 → 嵌入 422（见 MembersFrontMemberCreateBizFailEnvelope）。
 * 副作用（@Transactional）：INSERT/复用 members+members_info+wechat 关联+默认等级+随机会员卡号；密码 bcrypt；白名单校验。
 */
@Schema(name = "MembersFrontMemberCreateSuccessEnvelope")
public class MembersFrontMemberCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "双形态：h5 手机注册 {token:JWT 或 false}（MembersFrontLoginData）；其余注册结果会员行 29 键（MembersFrontMemberCreateResult）",
			oneOf = {MembersFrontLoginSuccessEnvelopeDoc.MembersFrontLoginDataDoc.class, MembersFrontMemberCreateResultDoc.class})
	public Object data;
}
