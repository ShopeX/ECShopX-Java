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
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；获取店铺分类详情成功信封（**标准 ApiResult**，DistributorCategoryController:240-253）。
 * data 两形态（{@code DistributorCategoryService.getInfo} 按 company_id + category_id selectOne）：
 * 1) categoryId 空白/非数值（tryParseCategoryId 返回 empty）或分类不存在（getInfo 返回 Map.of()）→
 *    {@code ApiResult.ok(Collections.emptyList())} → **[]（空数组）**；
 * 2) 命中 → {@code ApiResult.ok(toRow(entity))} → 分类行恒 6 键（复用 {@code DistributionCategoryListRow}）。
 * 只读无副作用；本方法无 @Activated；类级无 @DingoResponse。
 */
@Schema(name = "DistributionCategoryInfoSuccessEnvelope")
public class DistributionCategoryInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "分类行（6 键对象）或 []（categoryId 非数值/分类不存在）",
			oneOf = {
				DistributionCategoryListSuccessEnvelopeDoc.DistributionCategoryListRowDoc.class,
				DistributionCategoryInfoEmptyArrayDoc.class
			})
	public Object data;

	@Schema(
			name = "DistributionCategoryInfoEmptyArray",
			description = "空数组形态：**恒 []**（categoryId 空白/非数值或分类不存在）")
	public static class DistributionCategoryInfoEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}