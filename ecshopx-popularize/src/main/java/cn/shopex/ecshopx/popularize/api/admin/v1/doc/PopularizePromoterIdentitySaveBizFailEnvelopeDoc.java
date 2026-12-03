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
 * 仅 OpenAPI 文档；保存推广员身份业务失败信封（HTTP 仍 200）：
 * BadRequestException / 单参 ResourceException（无嵌入码）→ 类级 DINGO_422 →
 * {@code {"data":{message,status_code:422}}}（无 code 键）。
 * 文案：推广员身份名称错误（name 均空白）/ id 格式错误（id 非数字）/
 * is_subordinates 格式错误（新建分支非整数）/ 未查询到更新数据（更新分支查无）。
 */
@Schema(
		name = "PopularizePromoterIdentitySaveBizFailEnvelope",
		description = "参数/更新失败（HTTP 200，data.status_code=422）")
public class PopularizePromoterIdentitySaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizePromoterIdentitySaveBizFailDataDoc data;

	@Schema(name = "PopularizePromoterIdentitySaveBizFailData")
	public static class PopularizePromoterIdentitySaveBizFailDataDoc {

		@Schema(
				description = "错误文案：推广员身份名称错误 / id 格式错误 / is_subordinates 格式错误 / 未查询到更新数据",
				example = "推广员身份名称错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}