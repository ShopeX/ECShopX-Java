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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 城市列表成功信封（标准 ApiResult，front KuController.getLocationList）。
 * 证据：{@code KujialeH5CitiesClient.fetchCities}——GET https://qhstatic-cos.kujiale.com/openapi/cities.json
 * （10s 连接/读取超时；可选 insecure-tls 配置）→ objectMapper.readValue(body, Object.class) **第三方 JSON 原样透传**。
 * data 键集证据：2026-12-06 经授权抓取远端文件（HTTP 200）——**省份对象数组**（31 元素，恒 {province,cities}；
 * cities 元素恒 {name,cityid}）；远端静态文件变更时需同步 schema。
 * 失败：非 200/空 body → 422 获取城市列表失败；JSON 非法 → 422 解析JSON数据失败；网络异常 → 422 获取城市列表失败: {原因}。
 */
@Schema(name = "KujialeFrontCitiesSuccessEnvelope")
public class KujialeFrontCitiesSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(arraySchema = @Schema(description = "省份数组（酷家乐 cities.json 原样透传；2 键 province/cities）"),
			schema = @Schema(implementation = KujialeFrontCityProvinceDoc.class))
	public List<KujialeFrontCityProvinceDoc> data;
}