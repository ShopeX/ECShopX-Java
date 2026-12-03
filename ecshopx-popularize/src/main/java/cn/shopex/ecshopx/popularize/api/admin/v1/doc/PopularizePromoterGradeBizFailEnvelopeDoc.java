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
 * 仅 OpenAPI 文档；推广员等级调整业务失败信封（HTTP 仍 200）：
 * BadRequestException / 单参 ResourceException（无嵌入码）→ 类级 DINGO_422 →
 * {@code {"data":{message,status_code:422}}}（无 code 键）。
 * 文案：参数错误（user_id 缺失/非数字/≤0；grade_level 无校验分支）/
 * 无效的推广员（按 user_id 查无、is_promoter≠1、company_id 不符）/ 更新失败（UPDATE 影响行数 ≠1，事务回滚）。
 */
@Schema(
		name = "PopularizePromoterGradeBizFailEnvelope",
		description = "参数/业务失败（HTTP 200，data.status_code=422）")
public class PopularizePromoterGradeBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizePromoterGradeBizFailDataDoc data;

	@Schema(name = "PopularizePromoterGradeBizFailData")
	public static class PopularizePromoterGradeBizFailDataDoc {

		@Schema(description = "错误文案：参数错误 / 无效的推广员 / 更新失败", example = "无效的推广员")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}