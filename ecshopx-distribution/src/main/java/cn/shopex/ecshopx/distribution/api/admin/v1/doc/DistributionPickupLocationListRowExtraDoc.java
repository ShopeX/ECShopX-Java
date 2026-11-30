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
 * 仅 OpenAPI 文档；自提点列表行相对详情行（{@code DistributionPickupLocationInfoRow}）的**附加键**
 * （PickupLocationListService.getPickupLocationList:180-185）。与详情行以 allOf 组合。
 * rel_distributor_name 仅 rel_distributor_id&gt;0 且解析到店铺名（含多语言）时追加。
 */
@Schema(name = "DistributionPickupLocationListRowExtra", description = "自提点列表行附加键（allOf 组合详情行）")
public class DistributionPickupLocationListRowExtraDoc {

	@Schema(description = "绑定店铺名（仅 rel_distributor_id>0 且解析到名称时出现；含多语言显示名）", nullable = true, example = "示例店铺")
	public String rel_distributor_name;
}