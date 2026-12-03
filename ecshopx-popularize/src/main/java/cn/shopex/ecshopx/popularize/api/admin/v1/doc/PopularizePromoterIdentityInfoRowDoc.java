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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；推广员身份行（PromoterIdentityQueryService.getPromoteridentityInfo:46-54，**恒 7 键**；
 * 列表行同形 getPromoteridentityList:82-90）。类型证据 PromoterIdentity 域。
 */
@Schema(name = "PopularizePromoterIdentityInfoRow", description = "推广员身份详情（恒 7 键）")
public class PopularizePromoterIdentityInfoRowDoc {

	@Schema(description = "身份 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "身份名称", example = "普通推广员")
	public String name;

	@Schema(description = "是否可发展下级（1=一级身份，不可设默认；0=普通身份）", example = "0")
	public Integer is_subordinates;

	@Schema(description = "是否默认身份（1=默认）", example = "1")
	public Integer is_default;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;
}