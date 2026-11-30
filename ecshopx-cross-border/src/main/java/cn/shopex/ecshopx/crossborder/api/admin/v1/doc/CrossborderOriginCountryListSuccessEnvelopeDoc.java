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

package cn.shopex.ecshopx.crossborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取产地国列表成功信封，对应
 * {@code ApiResult.ok(OriginCountryListService.list(...))}（:39-63）。
 * data 恒 2 键 list + total_count（**Integer**，(int) pageResult.getTotal()）；
 * 按 company_id + state=1 过滤，keywords 非空白时 origincountry_name LIKE %keywords%
 * （**未转义**），created 倒序。行恒 5 键。
 */
@Schema(name = "CrossborderOriginCountryListSuccessEnvelope")
public class CrossborderOriginCountryListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public CrossborderOriginCountryListDataDoc data;

	@Schema(name = "CrossborderOriginCountryListData")
	public static class CrossborderOriginCountryListDataDoc {

		@Schema(description = "产地国行（created 倒序；state=1）")
		public List<CrossborderOriginCountryListRowDoc> list;

		@Schema(description = "总条数（**Integer**）", example = "1")
		public Integer total_count;
	}

	@Schema(name = "CrossborderOriginCountryListRow", description = "产地国行（恒 5 键）")
	public static class CrossborderOriginCountryListRowDoc {

		@Schema(description = "产地国 id", example = "1")
		public Long origincountry_id;

		@Schema(description = "产地国名称（可 null）", example = "日本")
		public String origincountry_name;

		@Schema(description = "产地国国旗图片 URL（可 null）", example = "https://example.com/flag-jp.png")
		public String origincountry_img_url;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Integer updated;
	}
}