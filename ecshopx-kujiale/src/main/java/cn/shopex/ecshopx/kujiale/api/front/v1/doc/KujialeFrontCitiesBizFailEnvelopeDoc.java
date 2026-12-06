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
 * 仅 OpenAPI 文档；H5 城市列表失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code KujialeH5CitiesClient.fetchCities}——远端非 200/空 body/未知异常 → 「获取城市列表失败」；
 * JSON 解析失败 → 「解析JSON数据失败」；RestClientException → 「获取城市列表失败: {异常消息}」（动态后缀）。
 */
@Schema(
		name = "KujialeFrontCitiesBizFailEnvelope",
		description = "城市列表失败包装信封（HTTP 200，data.status_code=422）")
public class KujialeFrontCitiesBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KujialeFrontCitiesBizFailDataDoc data;

	@Schema(name = "KujialeFrontCitiesBizFailData")
	public static class KujialeFrontCitiesBizFailDataDoc {

		@Schema(description = "错误文案（获取城市列表失败 / 解析JSON数据失败 / 获取城市列表失败: {原因}）", example = "获取城市列表失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}