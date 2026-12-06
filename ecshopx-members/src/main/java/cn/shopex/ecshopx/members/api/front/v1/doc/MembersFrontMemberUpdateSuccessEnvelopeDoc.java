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
 * 仅 OpenAPI 文档；H5 更新会员成功信封（标准 ApiResult，front MembersController.updateMember）。
 * 证据：{@code WxappMemberUpdateMemberService.updateMember}——成功返回 memberAccountService.getMemberInfo(user,company)
 * = mapMembersTable 29 + toMembersInfoApiMap 21（重叠 5）= 45 键 + requestFields/datapassRequestFields（**未脱敏、含 region_mobile**，区别 GET 详情端）。
 * schema 复用 MembersFrontMemberUpdateData（allOf MemberInfoData + region_mobile；本端点无 gradeInfo/nextGradeInfo/totalConsumption/nickname/open_id/is_employee/is_relative 富化键）。
 * 失败：422 请填写数据!/未查询到更新数据/字段配置校验文案（可配）。
 * 副作用（@Transactional）：开放平台 member.modify（先远端后本地）→ UPDATE members_info → afterCommit 异步 dispatch（CRM/数云）→
 * wechat_users 资料补丁（claims unionid+open_id）→ OEM 数云 profile 修改 → 大润发 CRM 积分开启时第三方资料同步。
 */
@Schema(name = "MembersFrontMemberUpdateSuccessEnvelope")
public class MembersFrontMemberUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后会员完整行（47 键；未脱敏含 region_mobile；无 GET 详情端富化键）")
	public MembersFrontMemberUpdateDataDoc data;
}
