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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员签到提醒状态成功信封（标准 ApiResult，promotions front
 * MemberSignInController.getReminder → MemberSignInReminderService.getReminder）。
 *
 * <p>证据：data 恒 **4 键**。无提醒记录时 {@code loadOrDefault} 构造内存默认行
 * （enabled=false、subscribeAccepted=false，**不落库**），故 GET 无写副作用。
 *
 * <p>subscribed = enabled &amp;&amp; subscribe_accepted（前端按钮：true 表示已订阅且不可点）；
 * next_push_time 为已排定的下一次推送时刻（epoch 秒），**未排程时为 null**。
 */
@Schema(name = "PromotionsFrontSignInReminderSuccessEnvelope")
public class PromotionsFrontSignInReminderSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "提醒状态（恒 4 键）")
	public PromotionsFrontSignInReminderDataDoc data;

	@Schema(name = "PromotionsFrontSignInReminderData")
	public static class PromotionsFrontSignInReminderDataDoc {

		@Schema(description = "提醒开关（无记录 → false）", example = "true")
		public Boolean enabled;

		@Schema(description = "是否已授权订阅消息（无记录 → false）", example = "true")
		public Boolean subscribe_accepted;

		@Schema(description = "是否已订阅（= enabled && subscribe_accepted；前端 true 表示不可再点）", example = "true")
		public Boolean subscribed;

		@Schema(description = "下一次推送时刻（Unix 秒；**未排程 → null**）", example = "1765200000")
		public Integer next_push_time;
	}
}