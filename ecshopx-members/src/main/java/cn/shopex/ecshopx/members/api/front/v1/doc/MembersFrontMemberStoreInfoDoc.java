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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购行 storeInfo（SalespersonListService.toStoreInfoRow 13 键；查无店铺时仅 {name:""}）。
 */
@Schema(name = "MembersFrontMemberStoreInfo", description = "店铺信息 13 键")
public class MembersFrontMemberStoreInfoDoc {

	@Schema(description = "address（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public String address;

	@Schema(description = "name（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public String name;

	@Schema(description = "shop_code（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public String shop_code;

	@Schema(description = "mobile（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public String mobile;

	@Schema(description = "contact（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public String contact;

	@Schema(description = "distributor_id（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public Long distributor_id;

	@Schema(description = "logo（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public String logo;

	@Schema(description = "hour（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public String hour;

	@Schema(description = "parent_distributor_id（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public Long parent_distributor_id;

	@Schema(description = "lng（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public String lng;

	@Schema(description = "lat（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public String lat;

	@Schema(description = "is_distributor（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public Integer is_distributor;

	@Schema(description = "is_default（Distributor 域值；mobile/contact 解密；null 多数回退空串）", nullable = true)
	public Integer is_default;
}
