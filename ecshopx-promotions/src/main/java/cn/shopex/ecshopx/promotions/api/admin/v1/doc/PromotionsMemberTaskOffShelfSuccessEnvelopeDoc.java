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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；下架会员任务成功信封（标准 ApiResult，MemberTaskLifecycleService.offShelf → snapshot）。
 * data 恒 6 键 task_id/display_status（下架后恒 expired）/published（1）/off_shelf（1）/begin_time/end_time（0 → null）。
 * **仅 pending_start/in_progress 可下架**（draft/expired → 422「当前状态不可下架」）。
 * 副作用（@Transactional）：UPDATE off_shelf=1、updated=now WHERE published=1 且 off_shelf=0（0 行 → 同 422）；
 * 不改 config_version；无异步任务。POST 触发 @ShopLog。@Activated(routeAlias="promotions.member_task.off_shelf.post")。
 */
@Schema(name = "PromotionsMemberTaskOffShelfSuccessEnvelope")
public class PromotionsMemberTaskOffShelfSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "下架快照（恒 6 键）")
	public PromotionsMemberTaskLifecycleDataDoc data;

	@Schema(name = "PromotionsMemberTaskLifecycleData", description = "发布/下架快照（恒 6 键）")
	public static class PromotionsMemberTaskLifecycleDataDoc {

		@Schema(description = "任务 ID", example = "1")
		public Long task_id;

		@Schema(description = "展示态（下架后恒 expired；发布后 pending_start/in_progress）", example = "expired")
		public String display_status;

		@Schema(description = "发布标记（0/1；下架后 1）", example = "1")
		public Integer published;

		@Schema(description = "下架标记（0/1；下架后 1）", example = "1")
		public Integer off_shelf;

		@Schema(description = "开始时间（Unix 秒；0 → null）", example = "1765296000")
		public Integer begin_time;

		@Schema(description = "结束时间（Unix 秒；0 → null）", example = "1765555200")
		public Integer end_time;
	}
}