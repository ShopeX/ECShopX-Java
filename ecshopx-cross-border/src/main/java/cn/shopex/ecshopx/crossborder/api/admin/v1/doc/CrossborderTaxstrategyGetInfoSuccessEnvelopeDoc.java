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
 * 仅 OpenAPI 文档；税费策略详情成功信封，对应
 * {@code ApiResult.ok(TaxstrategyInfoQueryService.getInfo(...))}（:44-94）。
 * 按 id + company_id + state=1 查行，不存在 → 422 操作失败。
 * data 恒 7 键：company_id/id/taxstrategy_name/state/created/updated/taxstrategy_content。
 * content 存储字符串须解析为 JSON **数组**（空/解析失败/非数组 → 422 操作失败）；
 * 元素为对象/数组直接透传，字符串元素再解析为任意 JSON 值（解析失败 → 422），
 * 标量元素（数字/布尔/null）→ 422 操作失败。内层键代码不读取（完全透传，无固定键）。
 */
@Schema(name = "CrossborderTaxstrategyGetInfoSuccessEnvelope")
public class CrossborderTaxstrategyGetInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "策略详情（恒 7 键）")
	public CrossborderTaxstrategyGetInfoDataDoc data;

	@Schema(name = "CrossborderTaxstrategyGetInfoData")
	public static class CrossborderTaxstrategyGetInfoDataDoc {

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "策略 id", example = "1")
		public Long id;

		@Schema(description = "策略名称（可 null）", example = "跨境综合税")
		public String taxstrategy_name;

		@Schema(description = "状态（查询过滤 state=1，成功恒 1）", example = "1")
		public Integer state;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Integer updated;

		@Schema(
				description = "策略内容（恒 JSON 数组；元素为对象/数组/由字符串元素解析出的任意 JSON 值；"
						+ "内层键完全透传，无固定键。存储非数组/空/解析失败/标量元素 → 422 操作失败）",
				example = "[{}]")
		public List<Object> taxstrategy_content;
	}
}