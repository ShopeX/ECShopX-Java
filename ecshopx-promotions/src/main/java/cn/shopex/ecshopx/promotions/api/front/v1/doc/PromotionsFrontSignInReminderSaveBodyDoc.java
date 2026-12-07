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
 * 仅 OpenAPI 文档；会员签到提醒开关请求体（promotions front
 * MemberSignInController.saveReminder，{@code @FlexibleBody Map}，**required 默认 true**）。
 *
 * <p>证据：服务只读 **enabled** 一键（{@code parseBoolean}：Boolean 原值；
 * 字符串 "1" 或忽略大小写 "true" → true；**其余一律 false**，含 null/空串/"0"/"yes"）。
 *
 * <p>开启前置：{@code subscribe_accepted} 必须已为 true，否则 BadRequestException
 * 「请先授权订阅消息后再开启提醒」（类级 DINGO_422 → 嵌入 422）。
 */
@Schema(
		name = "PromotionsFrontSignInReminderSaveBody",
		description = "提醒开关请求体（1 键；@FlexibleBody 支持 JSON / form / multipart）")
public class PromotionsFrontSignInReminderSaveBodyDoc {

	@Schema(
			description =
					"提醒开关（可选键，但**缺失即按 false 处理**）。宽松布尔：Boolean 原值；"
							+ "字符串 \"1\" 或忽略大小写 \"true\" → true；其余（null/空串/\"0\"/其他文本）→ false。"
							+ "**置 true 前须已授权订阅消息**，否则嵌入 422「请先授权订阅消息后再开启提醒」；"
							+ "置 false 会清空 next_push_time 撤销排程",
			example = "true")
	public Object enabled;
}