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
 * 仅 OpenAPI 文档；更新会员基础信息成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * MembersController.updateMember:2066）。data 为 members_info 更新后回读行（恒 20 键，见 MembersMemberBasicUpdateRow）。
 * 证据：{@code AdminMemberMembersInfoUpdateService.updateMember}（:56-166，@Transactional）——用户不存在 → 422「用户不存在」；
 * UPDATE members_info（部分字段 + updated + other_params 合并/重置 + habbit JSON）；updateById 0 行/回读缺失 → 422「未查询到更新数据」；
 * **afterCommit 异步 dispatch** MembersUpdateMemberSuccessDispatchPublisher.publish(data)（CRM/数云等同步监听器）。
 * 失败（均嵌入 422）：用户ID必传 / 用户ID格式错误 / 请填写数据! / 生日格式错误 / 爱好参数格式错误 / 其他参数格式错误 / 用户不存在 / 未查询到更新数据。
 * @Activated(routeAlias="member.update")（与 PATCH /api/v1/member 共享 alias；operationId 用 member.update.put 区分）。
 */
@Schema(name = "MembersMemberBasicUpdateSuccessEnvelope")
public class MembersMemberBasicUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "members_info 更新后回读行（恒 20 键；other_params 为 JSON 字符串）")
	public MembersMemberBasicUpdateRowDoc data;
}