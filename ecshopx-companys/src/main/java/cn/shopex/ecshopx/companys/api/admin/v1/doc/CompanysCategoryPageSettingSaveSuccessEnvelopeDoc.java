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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存分类页页面风格设置成功信封，对应
 * {@code ApiResult.ok(CategoryPageSettingRedisService.save(companyId, style))}：
 * data 恒 {style:入参值}（Redis 写入并回读校验一致后才返回）。
 */
@Schema(name = "CompanysCategoryPageSettingSaveSuccessEnvelope")
public class CompanysCategoryPageSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 {style:入参值}）")
	public CompanysCategoryPageSettingSaveDataDoc data;

	@Schema(name = "CompanysCategoryPageSettingSaveData")
	public static class CompanysCategoryPageSettingSaveDataDoc {

		@Schema(description = "已保存的页面风格（category/items）", allowableValues = {"category", "items"}, example = "items")
		public String style;
	}
}