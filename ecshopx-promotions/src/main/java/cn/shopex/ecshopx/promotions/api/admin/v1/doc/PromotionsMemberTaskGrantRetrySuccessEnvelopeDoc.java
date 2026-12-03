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
 * 仅 OpenAPI 文档；会员任务补发奖励成功信封（标准 ApiResult，MemberTaskGrantRetryService.retry）。
 * data 恒 5 键 grant_id/task_id/status（重查 grant 状态）/retry_count（+1 后）/attempt_result（枚举小写）。
 * **HTTP 200 不代表补发成功**：attempt_result=failed 时仍成功信封（error_message 见完成明细）。
 * 副作用（@Transactional）：UPDATE failed→pending（retry_count+1、error_message 清空）→ 同步执行发奖
 * （claim pending→granted + 按 reward_snapshot 发积分/券端口；异常 → failed + error_message ≤512）；不新建 completion。
 * POST 触发 @ShopLog。@Activated(routeAlias="promotions.member_task.grant_retry.post")。
 */
@Schema(name = "PromotionsMemberTaskGrantRetrySuccessEnvelope")
public class PromotionsMemberTaskGrantRetrySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "补发结果（恒 5 键）")
	public PromotionsMemberTaskGrantRetryDataDoc data;

	@Schema(name = "PromotionsMemberTaskGrantRetryData")
	public static class PromotionsMemberTaskGrantRetryDataDoc {

		@Schema(description = "发奖记录 ID（path 回显）", example = "1")
		public Long grant_id;

		@Schema(description = "任务 ID（path 回显）", example = "1")
		public Long task_id;

		@Schema(description = "补发后 grant 状态（granted 成功 / failed 再次失败 / pending 等；重查值）", example = "granted")
		public String status;

		@Schema(description = "累计重试次数（本次 +1 后）", example = "2")
		public Integer retry_count;

		@Schema(description = "本次尝试结果（枚举小写）：granted / failed / skipped_gate / skipped_no_pending（并发已被处理）/ already_granted / skipped",
				example = "granted")
		public String attempt_result;
	}
}