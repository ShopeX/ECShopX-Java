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
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；获取设置信息成功信封，对应
 * {@code ApiResult.ok(...)}（CrossBorderSetController.getInfo:78-98）。
 * data 两形态（{@code CrossBorderSetInfoQueryService.findByCompanyId}：
 * 按 company_id LIMIT 1 查 crossborder_set）：
 * 1) 无行 → **[]（空数组）**；
 * 2) 命中 → {@code CrossBorderSetInfoDto} 恒 4 键（@JsonProperty snake：
 * tax_rate String / quota_tip String / crossborder_show Integer / logistics String，可 null）。
 */
@Schema(name = "CrossborderSetGetInfoSuccessEnvelope")
public class CrossborderSetGetInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "设置信息（4 键对象）或 []（未设置）",
			oneOf = {CrossborderSetGetInfoDataDoc.class, CrossborderSetGetInfoEmptyArrayDoc.class})
	public Object data;

	@Schema(name = "CrossborderSetGetInfoData", description = "跨境设置（恒 4 键，CrossBorderSetInfoDto）")
	public static class CrossborderSetGetInfoDataDoc {

		@Schema(description = "税率（字符串，可 null）", example = "0.1")
		public String tax_rate;

		@Schema(description = "额度提示文案（字符串，可 null）", example = "跨境电商年度额度提示")
		public String quota_tip;

		@Schema(description = "跨境展示开关（Integer，可 null）", example = "1")
		public Integer crossborder_show;

		@Schema(description = "物流说明（字符串，可 null）", example = "跨境物流说明")
		public String logistics;
	}

	@Schema(
			name = "CrossborderSetGetInfoEmptyArray",
			description = "未设置空数组形态：**恒 []**（company_id 查无 crossborder_set 行）")
	public static class CrossborderSetGetInfoEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}