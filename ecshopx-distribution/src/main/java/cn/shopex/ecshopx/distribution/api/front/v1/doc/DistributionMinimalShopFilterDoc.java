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
 * 仅 OpenAPI 文档；查询条件回显 filter（固定 3 键 company_id/distributor_self=0/is_valid=true + 条件 4 键：distributor_id/category_id/regionauth_id/first_letter 仅生效时出现）。
 */
@Schema(name = "DistributionMinimalShopFilter")
public class DistributionMinimalShopFilterDoc {

	@Schema(description = "企业 id", example = "11")
	public Long company_id;

	@Schema(description = "恒 0（排除总店）", example = "0")
	public Integer distributor_self;

	@Schema(description = "恒字符串 true", example = "true")
	public String is_valid;

	@Schema(description = "店铺 id 过滤（仅 >0 时出现）", example = "1")
	public Long distributor_id;

	@Schema(description = "分类 id 回显（**仅回显不参与查询过滤**；>0 时出现）", example = "3")
	public Integer category_id;

	@Schema(description = "区域授权 id 过滤（仅 >0 时出现）", example = "2")
	public Integer regionauth_id;

	@Schema(description = "首字母过滤（仅非空时出现）", example = "S")
	public String first_letter;
}
