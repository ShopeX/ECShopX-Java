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
 * 仅 OpenAPI 文档；发布会员任务成功信封（标准 ApiResult，MemberTaskLifecycleService.publish → snapshot）。
 * data 恒 6 键（复用 PromotionsMemberTaskLifecycleData；发布后 published=1、off_shelf=0、display_status=pending_start 或 in_progress）。
 * **仅 draft 且 end_time>now（或 0）可发布**；expired → 422「任务已过期，无法发布」；其他非 draft → 422「仅待发布状态可发布」。
 * 副作用（@Transactional）：UPDATE published=1、updated=now WHERE published=0 且 off_shelf=0（0 行 → 422 仅待发布）；
 * 不改 config_version；无异步任务。POST 触发 @ShopLog。@Activated(routeAlias="promotions.member_task.publish.post")。
 */
@Schema(name = "PromotionsMemberTaskPublishSuccessEnvelope")
public class PromotionsMemberTaskPublishSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发布快照（恒 6 键；published=1、off_shelf=0）")
	public PromotionsMemberTaskOffShelfSuccessEnvelopeDoc.PromotionsMemberTaskLifecycleDataDoc data;
}