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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺分类行（DistributorCategoryRowMapper.toRow，恒 6 键）。category_code 创建时随机 8 位大写 HEX。
 */
@Schema(name = "DistributionCategoryRow")
public class DistributionCategoryRowDoc {

	@Schema(description = "分类 id（自增）", example = "3")
	public Long category_id;

	@Schema(description = "企业 id", example = "11")
	public Long company_id;

	@Schema(description = "分类名称", example = "餐饮")
	public String category_name;

	@Schema(description = "分类编号（8 位大写 HEX）", example = "A1B2C3D4")
	public String category_code;

	@Schema(description = "创建时间（秒，排序键 DESC）", example = "1767225600")
	public Long created;

	@Schema(description = "更新时间（秒）", example = "1767225600")
	public Long updated;
}
