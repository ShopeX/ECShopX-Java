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
 * 仅 OpenAPI 文档；会员信息成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * MembersController.getMemberInfo:238-239）。data 三形态：完整会员行（62 键）/ 占位（3 键）/ 空数组 []。
 * 证据：{@code AdminMemberGetMemberInfoService.getMemberInfo}（:90-131）。
 * 副作用：只读查询 + 配置字段富化（checkIsNeedInit 可能初始化默认字段）+ 营销中心签名 HTTP 调用（有 unionid 时）；
 * @DataPass 阻断时脱敏 mobile/username/birthday/address/sex。@Activated(routeAlias="member.info")。
 */
@Schema(name = "MembersMemberInfoSuccessEnvelope")
public class MembersMemberInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "会员信息：命中为完整行（62 键）；user_id/mobile 均未提供为占位（3 键）；user_id 非法或行查无为 []",
			oneOf = {
				MembersMemberInfoRowDoc.class,
				MembersMemberInfoPlaceholderDoc.class,
				MembersMemberInfoEmptyArrayDoc.class
			})
	public Object data;
}