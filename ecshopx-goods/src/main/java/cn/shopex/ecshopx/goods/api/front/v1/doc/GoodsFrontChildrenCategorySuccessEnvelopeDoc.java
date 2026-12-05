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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；wxapp 分类子分类成功信封（标准 ApiResult）。getWxappChildrenCategorys：parent_id=path cat_id 原样字符串等值；
 * distributor_id 非 null 且 ≠0 才过滤；行 fromListEntity 25 平铺键 + 多语言覆盖；created DESC 前 100 条；无 tree/whitelist/分润。只读。
 */
@Schema(name = "GoodsFrontChildrenCategorySuccessEnvelope")
public class GoodsFrontChildrenCategorySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "子分类 data（2 固定键）")
	public GoodsFrontChildrenCategoryData data;

	@Schema(name = "GoodsFrontChildrenCategoryData", description = "子分类分页（total_count/list；行 25 平铺键）")
	public static class GoodsFrontChildrenCategoryData {

		@Schema(description = "命中总数（COUNT；分页固定第 1 页 100 条）", example = "1")
		public Long total_count;

		@Schema(description = "子分类行列表（fromListEntity 25 平铺键，多数字符串化；created DESC；无命中 []）")
		public java.util.List<GoodsFrontCategoryFlatRowDoc> list;
	}
}
