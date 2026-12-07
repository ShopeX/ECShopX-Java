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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；广告关联门店行（loadRelDistributorsGrouped，恒 2 键）。
 */
@Schema(name = "ThemeFrontAdListRelDistributor", description = "广告关联门店（2 键）")
public class ThemeFrontAdListRelDistributorDoc {

	@Schema(description = "门店 ID", example = "12")
	public Long distributor_id;

	@Schema(description = "门店名称", example = "示例门店")
	public String distributor_name;
}
