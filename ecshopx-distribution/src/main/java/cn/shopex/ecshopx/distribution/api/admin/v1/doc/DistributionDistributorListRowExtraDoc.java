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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取店铺列表行相对基础门店行（{@code DistributionAdminListRow}）的**附加键**
 * （DistributorListQueryHandlerImpl.handle:96-132）。与基础行以 allOf 组合：
 * is_openAccount（是否开通 Adapay 账户）、link（小程序跳转链接）、discountCardList（进行中优惠券）恒追加；
 * itemList 仅 show_items≠0 时追加。总部占位行（distributor_id 缺失/0）跳过这些附加键。
 */
@Schema(name = "DistributionDistributorListRowExtra", description = "店铺列表行附加键（allOf 组合基础门店行）")
public class DistributionDistributorListRowExtraDoc {

	@Schema(description = "是否开通 Adapay 账户（总部占位行无此键）", example = "true")
	public Boolean is_openAccount;

	@Schema(description = "小程序跳转链接（pages/index?dtid={distributor_id}；总部占位行无此键）", example = "pages/index?dtid=1")
	public String link;

	@ArraySchema(
			schema = @Schema(implementation = DistributionDistributorListCouponDoc.class),
			arraySchema = @Schema(description = "进行中优惠券数组（无则 []；总部占位行无此键）"))
	public List<DistributionDistributorListCouponDoc> discountCardList;

	@ArraySchema(
			schema = @Schema(implementation = DistributionDistributorListItemDoc.class),
			arraySchema = @Schema(description = "展示商品数组（仅 show_items≠0 时出现，每店最多 10 条；总部占位行无此键）"))
	public List<DistributionDistributorListItemDoc> itemList;
}