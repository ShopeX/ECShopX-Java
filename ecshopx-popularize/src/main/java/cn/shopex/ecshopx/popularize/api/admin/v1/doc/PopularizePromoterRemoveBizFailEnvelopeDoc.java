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
 * 仅 OpenAPI 文档；调整推广员上下级关系业务失败信封（HTTP 仍 200）：
 * BadRequestException / 单参 ResourceException（无嵌入码）→ 类级 DINGO_422 →
 * {@code {"data":{message,status_code:422}}}（无 code 键）。
 * 文案：参数错误（user_id 空白/≤0；new_user_id 非数字/<0）/ 当前不是推广员-（user_id 非数字或查无行）/
 * 自己不能调到自己 / 无效的推广员（company 不符）/ 不能移动到下级（新上级祖先链含本人，≤100 层）/
 * 无效的上级！（新上级查无）/ 无效的上级。（新上级 company 不符）/
 * 无效的上级-（**当前实现检查的是被调整者本人的 disabled≠0**）/ 更新失败（UPDATE 影响 0 行，事务回滚）。
 */
@Schema(
		name = "PopularizePromoterRemoveBizFailEnvelope",
		description = "参数/业务失败（HTTP 200，data.status_code=422）")
public class PopularizePromoterRemoveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizePromoterRemoveBizFailDataDoc data;

	@Schema(name = "PopularizePromoterRemoveBizFailData")
	public static class PopularizePromoterRemoveBizFailDataDoc {

		@Schema(
				description =
						"错误文案：参数错误 / 当前不是推广员- / 自己不能调到自己 / 无效的推广员 / 不能移动到下级 /"
								+ " 无效的上级！ / 无效的上级。 / 无效的上级- / 更新失败",
				example = "不能移动到下级")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}