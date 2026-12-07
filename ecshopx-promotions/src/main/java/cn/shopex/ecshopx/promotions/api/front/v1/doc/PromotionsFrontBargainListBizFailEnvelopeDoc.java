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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；砍价列表数据解析失败信封（**HTTP 仍 200**，类级 {@code @DingoResponse(resource = DINGO)}
 * → {@code {"data":{message,status_code:422}}}，无 code/msg 键）。
 *
 * <p>唯一可证文案：**数据解析失败** —— 行的 {@code people_range} 或 {@code help_pics} 列存了非法 JSON 时，
 * {@code readJsonMapPeopleRangeNullable} / {@code readHelpPicsListForRow} 抛 ResourceException。
 * （{@code bargain_range} 解析失败不抛错，回落 []。）
 */
@Schema(
		name = "PromotionsFrontBargainListBizFailEnvelope",
		description = "砍价列表数据解析失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontBargainListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontBargainListBizFailDataDoc data;

	@Schema(name = "PromotionsFrontBargainListBizFailData")
	public static class PromotionsFrontBargainListBizFailDataDoc {

		@Schema(description = "错误文案，固定「数据解析失败」", example = "数据解析失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}