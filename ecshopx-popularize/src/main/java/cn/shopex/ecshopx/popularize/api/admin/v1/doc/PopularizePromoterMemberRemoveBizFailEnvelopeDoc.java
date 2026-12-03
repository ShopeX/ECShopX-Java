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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；调整会员上级关系业务失败信封（HTTP 仍 200）：
 * BadRequestException / 单参 ResourceException（无嵌入码）→ 类级 DINGO_422 →
 * {@code {"data":{message,status_code:422}}}（无 code 键）。
 * 文案：会员ID错误 / 推广员ID错误（参数解析）；自己不能调到自己（user_id==new_user_id）；
 * 当前不支持调整（会员查无 promoter 行或 pid 空/≤0）；当前已经是推广员（is_promoter 非 null 且 ≠0）；
 * 无效的上级（新上级查无/company 不符/is_promoter 空或 0/disabled≠0）；更新失败（UPDATE 影响 0 行）。
 */
@Schema(
		name = "PopularizePromoterMemberRemoveBizFailEnvelope",
		description = "参数/业务失败（HTTP 200，data.status_code=422）")
public class PopularizePromoterMemberRemoveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizePromoterMemberRemoveBizFailDataDoc data;

	@Schema(name = "PopularizePromoterMemberRemoveBizFailData")
	public static class PopularizePromoterMemberRemoveBizFailDataDoc {

		@Schema(
				description =
						"错误文案：会员ID错误 / 推广员ID错误 / 自己不能调到自己 / 当前不支持调整 / 当前已经是推广员 / 无效的上级 / 更新失败",
				example = "当前已经是推广员")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}