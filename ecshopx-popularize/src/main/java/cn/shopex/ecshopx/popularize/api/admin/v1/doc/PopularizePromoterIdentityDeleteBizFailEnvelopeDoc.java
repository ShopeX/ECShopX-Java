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
 * 仅 OpenAPI 文档；删除推广员身份业务失败信封（HTTP 仍 200）：
 * BadRequestException / 单参 ResourceException（无嵌入码）→ 类级 DINGO_422 →
 * {@code {"data":{message,status_code:422}}}（无 code 键）。
 * 文案：ID错误（id 均空白/非数字/<1）/ 不能删除（本公司仍有推广员引用该身份，COUNT>0）。
 */
@Schema(
		name = "PopularizePromoterIdentityDeleteBizFailEnvelope",
		description = "参数/占用失败（HTTP 200，data.status_code=422）")
public class PopularizePromoterIdentityDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizePromoterIdentityDeleteBizFailDataDoc data;

	@Schema(name = "PopularizePromoterIdentityDeleteBizFailData")
	public static class PopularizePromoterIdentityDeleteBizFailDataDoc {

		@Schema(description = "错误文案：ID错误 / 不能删除", example = "不能删除")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}