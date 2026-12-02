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
 * 仅 OpenAPI 文档；绑定导购关系成功信封（**标准 ApiResult**，{@code ApiResult.ok({success})}，
 * MembersController.bindUserSalespersonRel:1136-1139）。data 恒 1 键 success（boolean）。
 * 证据：{@code AdminBindUserSalespersonRelService.bindUserSalespersonRel}（:57-171）：
 * 导购归属校验 0 → 422「导购员不存在」；userIds 空 → success=false；按 unionid 展开同会员关联，逐 uid 解绑旧关系 + 绑定/插入目标导购关系
 * （更新 0 行 → 422「未查询到更新数据」）+ 写 work_wechat_rel_logs；success=最后一次写入结果。
 * 副作用：UPDATE/INSERT work_wechat_rel + INSERT work_wechat_rel_logs（逐 uid 事务）。
 * @Activated(routeAlias="member.bindusersalesperson.update")。
 */
@Schema(name = "MembersBindSalespersonSuccessEnvelope")
public class MembersBindSalespersonSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 success）")
	public MembersBindSalespersonDataDoc data;

	@Schema(name = "MembersBindSalespersonData")
	public static class MembersBindSalespersonDataDoc {

		@Schema(description = "是否绑定成功（最后一次写入结果；userIds 空 → false）", example = "true")
		public Boolean success;
	}
}