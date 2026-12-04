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
 * 仅 OpenAPI 文档；团长创建活动成功 data（新活动主表行恒 17 键；**start/end_time 为 epoch int 原值，无列表端点的文本转换**；无 items/ziti/聚合键）。
 * 副作用（事务）：INSERT community_activity + 逐商品 INSERT community_activity_item（快照价格/库存/规格描述）+ 逐自提点 INSERT community_activity_ziti；任一失败回滚 → 422 活动创建失败。
 */
@Schema(name = "CommunityCreateActivityData")
public class CommunityCreateActivityDataDoc {

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Long activity_id;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Long company_id;

	@Schema(description = "DB 落库原值（缺省 0）")
	public Integer distributor_id;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Long chief_id;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public String activity_name;

	@Schema(description = "落库值（空白输入 → []）", nullable = true)
	public String activity_pics;

	@Schema(description = "落库值（空白输入 → 空串）", nullable = true)
	public String activity_desc;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public String activity_intro;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Integer start_time;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Integer end_time;

	@Schema(description = "DB 落库原值（缺省 \"public\"）")
	public String activity_status;

	@Schema(description = "DB 落库原值（缺省 \"PENDING\"）")
	public String delivery_status;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Integer delivery_time;

	@Schema(description = "DB 落库原值（缺省 \"ban\"）")
	public String aftersales_setting;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Integer created_at;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public Integer updated_at;

	@Schema(description = "DB 落库原值（可 null）", nullable = true)
	public String share_image_url;
}
