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
 * 仅 OpenAPI 文档；推广员直属下级列表参数失败信封（HTTP 仍 200）：
 * BadRequest → 方法级 DINGO_422 → {@code {"data":{message,status_code:422}}}。
 * message 固定「参数错误」：page/pageSize 空白/非整数/<1；promoter_id 非数字或 ≤0。
 */
@Schema(
		name = "PopularizePromoterChildrenBizFailEnvelope",
		description = "参数失败（HTTP 200，data.status_code=422）")
public class PopularizePromoterChildrenBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizePromoterChildrenBizFailDataDoc data;

	@Schema(name = "PopularizePromoterChildrenBizFailData")
	public static class PopularizePromoterChildrenBizFailDataDoc {

		@Schema(description = "错误文案，固定「参数错误」", example = "参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}