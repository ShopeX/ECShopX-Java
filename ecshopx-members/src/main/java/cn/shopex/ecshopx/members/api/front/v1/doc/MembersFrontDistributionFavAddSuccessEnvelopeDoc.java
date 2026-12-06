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
 * 仅 OpenAPI 文档；H5 收藏店铺成功信封（标准 ApiResult，front MembersController.addDistributionFav）。
 * 证据：{@code MemberDistributionFavAddService.addDistributionFav}/{@code toDistributionFavRowMap}——
 * **幂等**：已收藏返回既有行；未收藏插入 member_distribution_fav 后返回新行。data 恒 5 键收藏行。
 * **校验店铺存在性**（selectDistributorIdById 主键查询，**不按 company 过滤、不校验 is_valid**；未命中 → 422 店铺信息有误）。
 * 副作用：member_distribution_fav 插入（仅首次）；无异步/第三方。
 */
@Schema(name = "MembersFrontDistributionFavAddSuccessEnvelope")
public class MembersFrontDistributionFavAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "收藏行（恒 5 键；已收藏返回既有行）")
	public MembersFrontDistributionFavAddDataDoc data;

	@Schema(name = "MembersFrontDistributionFavAddData")
	public static class MembersFrontDistributionFavAddDataDoc {

		@Schema(description = "收藏记录 ID", example = "1")
		public Long fav_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "会员 user_id", example = "99")
		public Long user_id;

		@Schema(description = "店铺 ID（请求路径原值）", example = "1")
		public Long distributor_id;

		@Schema(description = "收藏时间（Unix 秒；已收藏时为原收藏时间）", example = "1700000000")
		public Long created;
	}
}
