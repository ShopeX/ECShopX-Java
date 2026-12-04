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
 * 仅 OpenAPI 文档；修改活动状态成功 data（恒 2 键 activity_id/activity_status 回显）。
 * 副作用（事务）：UPDATE activity_status + updated_at；fail/success → 组装取消订单批次，提交后 dispatch slow 队列异步取消。
 */
@Schema(name = "CommunityActivityStatusData")
public class CommunityActivityStatusDataDoc {

	@Schema(description = "活动 id（long 回显）", example = "1")
	public Long activity_id;

	@Schema(description = "目标状态回显", example = "success")
	public String activity_status;
}
