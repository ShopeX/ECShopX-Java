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
 * 仅 OpenAPI 文档；role_data 角色行（OperatorDeliveryStaffRoleDataService.roleToRow 恒 8 键；permission JSON 解码对象，非法 → null；role_id ASC）。
 */
@Schema(name = "DistributionSelfDeliveryRoleRow")
public class DistributionSelfDeliveryRoleRowDoc {

	@Schema(description = "角色 id")
	public Long role_id;

	@Schema(description = "企业 id")
	public Long company_id;

	@Schema(description = "店铺 id")
	public Long distributor_id;

	@Schema(description = "角色名")
	public String role_name;

	@Schema(description = "角色来源")
	public String role_source;

	@Schema(description = "权限（JSON 解码对象；空白/非法 → null）", nullable = true)
	public Object permission;

	@Schema(description = "创建时间")
	public Object created;

	@Schema(description = "更新时间")
	public Object updated;
}
