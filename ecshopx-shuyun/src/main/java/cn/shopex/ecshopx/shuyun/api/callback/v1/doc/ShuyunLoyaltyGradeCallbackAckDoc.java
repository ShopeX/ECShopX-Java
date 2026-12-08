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

package cn.shopex.ecshopx.shuyun.api.callback.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；数云等级变更回调应答（**HTTP 恒 200**，PHP 兼容三键信封）。
 *
 * <p>键顺序固定 msg / code / success；**code 与 success 均为字符串**。
 *
 * <p>成功：{@code {"msg":"","code":"10000","success":"true"}}（等级未变化也返回成功）。
 *
 * <p>失败 code：40001 INVALID_JSON、40301 APP_ID_REQUIRED、40302 UNKNOWN_APP、
 * 40303 LOYALTY_GRADE_CALLBACK_DISABLED、40304 CALLBACK_IDENTITY_SECRET_NOT_CONFIGURED、
 * 40305 INVALID_SIGN、40306 REPLAY_OR_STALE、40307 AMBIGUOUS_PLAT_CODE、
 * 42201（业务 IllegalArgumentException，如 id/grade 缺失、GRADE_NOT_MAPPED、MEMBER_NOT_FOUND）、
 * 42203（其它异常，msg 为「异常类名: 文案」）。**msg 超过 200 字符会被截断**。
 */
@Schema(
		name = "ShuyunLoyaltyGradeCallbackAck",
		description = "数云等级变更回调应答（HTTP 200；msg/code/success 三键，值均为字符串）")
public class ShuyunLoyaltyGradeCallbackAckDoc {

	@Schema(
			description = "说明文案（成功为空串；失败为错误标识或异常文案，**超 200 字符截断**）",
			example = "")
	public String msg;

	@Schema(
			description = "结果码（字符串）",
			example = "10000",
			allowableValues = {
				"10000", "40001", "40301", "40302", "40303", "40304", "40305", "40306", "40307",
				"42201", "42203"
			})
	public String code;

	@Schema(
			description = "成功标志（**字符串** true/false）",
			example = "true",
			allowableValues = {"true", "false"})
	public String success;
}