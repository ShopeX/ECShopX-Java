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
 * 仅 OpenAPI 文档；批量更新注册分销商成功信封（**标准 ApiResult**，{@code ApiResult.ok(out)}，
 * MembersController.reChangeRegDistributor:1346）。data 恒 3 键 status/message/affected_rows。
 * 证据：{@code AdminMemberReChangeRegDistributorService.reChangeRegDistributor}（:107-143）：
 * 门店已一致 → {status:true, message:"所有会员门店已一致，无需更新", affected_rows:0}；
 * 否则 UPDATE op_distributor + updated → {status:true, message:"更新成功", affected_rows:更新行数}。
 * 副作用：UPDATE members.op_distributor + 通知导购端解绑（营销中心，best-effort）+ 门店好友关系同步（best-effort）。
 * @Activated(routeAlias="member.update.reg_distributor")。
 */
@Schema(name = "MembersReChangeRegDistributorSuccessEnvelope")
public class MembersReChangeRegDistributorSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 3 键 status/message/affected_rows）")
	public MembersReChangeRegDistributorDataDoc data;

	@Schema(name = "MembersReChangeRegDistributorData")
	public static class MembersReChangeRegDistributorDataDoc {

		@Schema(description = "操作是否成功（固定 true）", example = "true")
		public Boolean status;

		@Schema(description = "结果文案：更新成功 / 所有会员门店已一致，无需更新", example = "更新成功")
		public String message;

		@Schema(description = "实际更新行数（门店一致跳过 → 0）", example = "2")
		public Integer affected_rows;
	}
}