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
 * 仅 OpenAPI 文档；会员任务完成明细行（MemberTaskCompletionListService.toListItem，恒 9 键）。
 * SQL：member_task_completion（voided=0）LEFT JOIN member_task_reward_grant；completion_id DESC。
 */
@Schema(name = "PromotionsMemberTaskCompletionRow")
public class PromotionsMemberTaskCompletionRowDoc {

	@Schema(description = "完成记录 ID", example = "1")
	public Long completion_id;

	@Schema(description = "会员用户 ID", example = "2")
	public Long user_id;

	@Schema(description = "会员昵称（**当前实现恒 \"\"**：listMemberSummariesByUserIds 摘要无 nickname 键）", example = "")
	public String nickname;

	@Schema(description = "完成时间（Unix 秒）", example = "1765296000")
	public Integer completed_at;

	@Schema(description = "完成时间文本（yyyy-MM-dd HH:mm:ss **固定 Asia/Shanghai**；0 → \"\"）", example = "2026-12-10 00:00:00")
	public String completed_at_text;

	@Schema(description = "发奖记录 ID（LEFT JOIN 无发奖/0 → null）", example = "1")
	public Long grant_id;

	@Schema(description = "发奖状态（pending/granted/failed/cancelled；无发奖 → null）", example = "granted")
	public String grant_status;

	@Schema(description = "状态中文（待发放/已发放/发放失败/已作废；未知原样；无发奖 \"\"）", example = "已发放")
	public String grant_status_label;

	@Schema(description = "发奖失败原因（null → \"\"）", example = "")
	public String error_message;
}
