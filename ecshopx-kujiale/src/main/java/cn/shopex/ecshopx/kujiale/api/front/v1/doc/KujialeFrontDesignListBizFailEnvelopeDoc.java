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

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 设计师方案列表参数失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code KujialeDesignerWorksH5ListService.assertTagsParamsShape}——tags_params 非 null 且非数组且非空对象
 * （如字符串/非空 Map）→ ResourceException「参数无效」。
 */
@Schema(
		name = "KujialeFrontDesignListBizFailEnvelope",
		description = "方案列表参数失败包装信封（HTTP 200，data.status_code=422）")
public class KujialeFrontDesignListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KujialeFrontDesignListBizFailDataDoc data;

	@Schema(name = "KujialeFrontDesignListBizFailData")
	public static class KujialeFrontDesignListBizFailDataDoc {

		@Schema(description = "错误文案，固定：参数无效", example = "参数无效")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}