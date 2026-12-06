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
 * 仅 OpenAPI 文档；酷家乐城市省份行（cities.json 透传元素，2 键）。
 * 证据：2026-12-06 经授权抓取 https://qhstatic-cos.kujiale.com/openapi/cities.json（HTTP 200，31 省元素）——
 * 全部元素键集恒 {province, cities}；cities 元素键集恒 {name, cityid}（name 字符串，cityid 整数）。
 * 键集由远端静态文件决定，远端变更时需同步本 schema。
 */
@Schema(name = "KujialeFrontCityProvince", description = "省份行 2 键（province + cities）")
public class KujialeFrontCityProvinceDoc {

	@Schema(description = "省份名", example = "北京")
	public String province;

	@ArraySchema(arraySchema = @Schema(description = "省内城市数组（name/cityid 2 键）"),
			schema = @Schema(implementation = CityEntryDoc.class))
	public List<CityEntryDoc> cities;

	@Schema(name = "KujialeFrontCityEntry", description = "城市项 2 键")
	public static class CityEntryDoc {

		@Schema(description = "城市名", example = "北京")
		public String name;

		@Schema(description = "酷家乐城市 ID（整数）", example = "36")
		public Integer cityid;
	}
}