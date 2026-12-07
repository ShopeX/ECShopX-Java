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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置已读成功信封（**标准 ApiResult**，wsugc front
 * MessageController.setTohasRead → FrontUgcMessageMarkReadService.markRead）。
 *
 * <p>data 恒 4 键：**hasread 恒整数 1**、**message 恒「设置已读成功」**、to_user_id（当前会员，数值）、type（回显）。
 *
 * <p>**副作用**：UPDATE message SET has_read=true WHERE type=? AND to_user_id=?
 * （**不带 company_id 条件、也不校验影响行数**，无匹配也返回成功）。
 */
@Schema(
		name = "WsugcFrontMessageMarkReadSuccessEnvelope",
		description = "设置已读成功信封（标准 ApiResult；data 恒 4 键）")
public class WsugcFrontMessageMarkReadSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置结果（恒 4 键）")
	public WsugcFrontMessageMarkReadDataDoc data;

	@Schema(name = "WsugcFrontMessageMarkReadData", description = "设置结果（4 键）")
	public static class WsugcFrontMessageMarkReadDataDoc {

		@Schema(description = "**恒整数 1**（不是布尔）", example = "1")
		public Integer hasread;

		@Schema(description = "结果文案，恒「设置已读成功」", example = "设置已读成功")
		public String message;

		@Schema(description = "被置已读的会员 ID（当前会员；数值）", example = "102")
		public Long to_user_id;

		@Schema(description = "消息类型（回显 trim 后值）", example = "reply")
		public String type;
	}
}
