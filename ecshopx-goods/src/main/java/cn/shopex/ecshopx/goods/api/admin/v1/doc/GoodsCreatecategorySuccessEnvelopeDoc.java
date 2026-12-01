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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；平面创建分类成功响应体（ItemsCategoryController.createClassification）。
 * **非标准 ApiResult**：直接返回 {@code {"data":{"status":true}}}，无 code/msg 键。
 * 副作用（事务）：INSERT items_category + path 回写 + 多语言分类名 upsert；无 dispatch。
 */
@Schema(name = "GoodsCreatecategorySuccessEnvelope", description = "成功响应体 {data:{status:true}}（无 code/msg 键）")
public class GoodsCreatecategorySuccessEnvelopeDoc {

	@Schema(description = "结果对象")
	public GoodsCreatecategoryDataDoc data;

	@Schema(name = "GoodsCreatecategoryData")
	public static class GoodsCreatecategoryDataDoc {

		@Schema(description = "固定 true（创建成功）", example = "true")
		public Boolean status;
	}
}