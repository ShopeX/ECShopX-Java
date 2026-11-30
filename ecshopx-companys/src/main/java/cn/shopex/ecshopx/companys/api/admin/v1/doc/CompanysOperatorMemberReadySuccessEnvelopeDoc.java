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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；门店会员就绪成功信封，对应
 * {@code ApiResult.ok({ok:true} + OperatorStoreMemberReadinessService.ensureOfflineMemberAtStore(...))}：
 * data 恒 3 键 ok/synced/skipped。ok 恒 true；synced 与 skipped 互补：
 * 数云开放平台配置未启用/不合格（authValue/appId/appSecret/accessToken 缺失或 isOverDue=1）
 * 或会员已注册（shuyun_open_online_wxapp_sync_at>0 或 offline_reg_distributor>0）→ skipped=true；
 * 登记成功（member.register + UPDATE members.offline_reg_distributor）→ synced=true。
 */
@Schema(name = "CompanysOperatorMemberReadySuccessEnvelope")
public class CompanysOperatorMemberReadySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "就绪结果（恒 3 键，CompanysOperatorMemberReadyData）")
	public CompanysOperatorMemberReadyDataDoc data;

	@Schema(name = "CompanysOperatorMemberReadyData")
	public static class CompanysOperatorMemberReadyDataDoc {

		@Schema(description = "就绪标记，恒 true（失败走 422 信封，不会返回 ok=false）", example = "true")
		public Boolean ok;

		@Schema(description = "是否本次完成数云线下登记（成功登记 true；跳过 false）", example = "true")
		public Boolean synced;

		@Schema(description = "是否跳过登记（配置未启用/不合格/已注册 true；与 synced 互补）", example = "false")
		public Boolean skipped;
	}
}