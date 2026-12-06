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
 * 仅 OpenAPI 文档；H5 是否收藏店铺成功信封（标准 ApiResult，front MembersController.checkDistributionFav）。
 * 证据：{@code MemberDistributionFavCheckService.checkDistributionFav}——member_distribution_fav 按
 * company_id+user_id+distributor_id LIMIT 1 存在性判定。data 恒 1 键 is_fav（Boolean）。
 * **软失败恒 200 is_fav=false**：distributor_id 缺失/空白/非 Long、claims.user_id 空值形态
 * （null/false/0/空串/"0"/空集合/空 Map/空数组）或非数字串。
 * 只读，无副作用；company_id 解析失败 → 真实 401。
 */
@Schema(name = "MembersFrontDistributionFavCheckSuccessEnvelope")
public class MembersFrontDistributionFavCheckSuccessEnvelopeDoc {

	@Schema(description = "业务码，固定 200（软失败也为 200）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "判定结果（恒 1 键）")
	public MembersFrontDistributionFavCheckDataDoc data;

	@Schema(name = "MembersFrontDistributionFavCheckData")
	public static class MembersFrontDistributionFavCheckDataDoc {

		@Schema(description = "true=已收藏；false=未收藏或软失败（参数缺失/非法、匿名 user_id）", example = "true")
		public Boolean is_fav;
	}
}
