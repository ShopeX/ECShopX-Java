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
 * 仅 OpenAPI 文档；订单行 community_info（关联行 18 键 + activity_status 条件键 = 19 键上限；无关联 → {}）。
 */
@Schema(name = "CommunityOrderCommunityInfo")
public class CommunityOrderCommunityInfoDoc {

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object order_id;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object company_id;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object chief_id;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object chief_name;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object chief_avatar;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object activity_id;

	@Schema(description = "活动名（活动行存在且非空白时覆盖）", nullable = true)
	public Object activity_name;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object ziti_name;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object ziti_address;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object lng;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object lat;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object ziti_contact_user;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object ziti_contact_mobile;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object activity_trade_no;

	@Schema(description = "附加数据（JSON 解析 Map；失败/空白原样字符串）", nullable = true)
	public Object extra_data;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object created;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object updated;

	@Schema(description = "关联表列原值（可 null）", nullable = true)
	public Object rebate_ratio;

	@Schema(description = "活动状态（**条件键：活动行存在且 status 非 null**）", example = "public")
	public String activity_status;
}
