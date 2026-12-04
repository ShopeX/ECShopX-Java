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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；活动 ziti 元素（活动关联 5 键 + 团长自提点 18 键 putAll，ziti_id 重叠 = 22 键；chief 缺失的关联被跳过）。
 */
@Schema(name = "CommunityActivityListZiti")
public class CommunityActivityListZitiDoc {

	@Schema(description = "活动自提关联键", nullable = true)
	public Object id;

	@Schema(description = "活动自提关联键", nullable = true)
	public Object activity_id;

	@Schema(description = "活动自提关联键", nullable = true)
	public Object ziti_id;

	@Schema(description = "活动自提关联键", nullable = true)
	public Object condition_num;

	@Schema(description = "活动自提关联键", nullable = true)
	public Object remark;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object chief_id;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object ziti_name;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object province;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object city;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object area;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object regions_id;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object regions;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object address;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object lng;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object lat;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object ziti_contact_user;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object ziti_contact_mobile;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object ziti_pics;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object is_default;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object ziti_status;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object created_at;

	@Schema(description = "团长自提点列（chief 覆盖）", nullable = true)
	public Object updated_at;
}
