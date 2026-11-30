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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新店铺分类成功信封（**标准 ApiResult**，{@code ApiResult.ok(toRow(entity))}，
 * DistributorCategoryController:415-417）。**data 直接为分类行（恒 6 键）**，非列表包装。
 * 副作用（{@code DistributorCategoryService.update}，@Transactional）：按 company_id + category_id 命中后
 * 更新 category_name/category_code（trim）、updated=当前 Unix 秒；
 * 分类不存在 → ResourceException「未查询到更新数据」（控制器捕获 → HTTP 200 嵌入 422）；
 * DataIntegrityViolationException → ResourceException「数据保存失败」（控制器再抛 → 真实 HTTP 422 平铺）。
 * 行 schema 复用 {@code DistributionCategoryListRow}（同一实体 6 键）。
 */
@Schema(name = "DistributionCategoryUpdateSuccessEnvelope")
public class DistributionCategoryUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "更新后分类行（恒 6 键）",
			implementation = DistributionCategoryListSuccessEnvelopeDoc.DistributionCategoryListRowDoc.class)
	public DistributionCategoryListSuccessEnvelopeDoc.DistributionCategoryListRowDoc data;
}