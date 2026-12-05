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
 * 仅 OpenAPI 文档；distributor_list 元素（listDistributionNameRowsByIdsPaged，第 1 页 10 条 select 3 列）。
 */
@Schema(name = "GoodsFrontFilterDistributorRow", description = "店铺名行（3 固定键）")
public class GoodsFrontFilterDistributorRowDoc {

	@Schema(description = "店铺名（可 null）", example = "示例店铺", nullable = true)
	public String name;

	@Schema(description = "店铺编码（可 null）", nullable = true)
	public String shop_code;

	@Schema(description = "店铺 id", example = "9")
	public Long distributor_id;
}
