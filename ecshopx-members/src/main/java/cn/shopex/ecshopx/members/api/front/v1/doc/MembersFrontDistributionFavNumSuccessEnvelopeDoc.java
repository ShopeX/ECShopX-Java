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
 * 仅 OpenAPI 文档；H5 收藏店铺数成功信封（标准 ApiResult，front MembersController.getDistributionFavNum）。
 * 证据：{@code MemberDistributionFavGetNumService.getDistributionFavNum}——member_distribution_fav 计数（null → 0）。
 * **双分支**：query distributor_id 有效（非空非"0"）→ 按 company_id+distributor_id 全租户被收藏次数
 * （**不要求 user_id**；非 Long → total_count=0）；否则按 company_id+user_id 当前用户收藏总数（user_id 缺失 → 401）。
 * data 恒 1 键 total_count（Long）。只读，无副作用；无业务失败分支。
 */
@Schema(name = "MembersFrontDistributionFavNumSuccessEnvelope")
public class MembersFrontDistributionFavNumSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "计数结果（恒 1 键）")
	public MembersFrontDistributionFavNumDataDoc data;

	@Schema(name = "MembersFrontDistributionFavNumData")
	public static class MembersFrontDistributionFavNumDataDoc {

		@Schema(description = "计数（distributor_id 有效 → 该店铺全租户被收藏次数；否则当前用户收藏总数；无记录/非数字 distributor_id → 0）", example = "1")
		public Long total_count;
	}
}
