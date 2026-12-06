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
 * 仅 OpenAPI 文档；H5 取消收藏店铺成功信封（标准 ApiResult，front MembersController.deleteDistributionFav）。
 * 证据：{@code MemberDistributionFavRemoveService.deleteDistributionFav}——按 company_id+user_id+distributor_id
 * 等值删除 member_distribution_fav（幂等，0 行命中不报错）→ 控制器恒 data={status:true}（1 键，Boolean）。
 * 失败均为嵌入 422 信封（MembersFrontDistributionFavDeleteBizFailEnvelope）或真实 401/403。
 */
@Schema(name = "MembersFrontDistributionFavDeleteSuccessEnvelope")
public class MembersFrontDistributionFavDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public MembersFrontDistributionFavDeleteDataDoc data;

	@Schema(name = "MembersFrontDistributionFavDeleteData")
	public static class MembersFrontDistributionFavDeleteDataDoc {

		@Schema(description = "恒 true（幂等删除，无收藏记录也返回 true）", example = "true")
		public Boolean status;
	}
}
