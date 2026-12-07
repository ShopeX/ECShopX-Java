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
 * 仅 OpenAPI 文档；会员签到订阅回写请求体（promotions front
 * MemberSignInController.subscribeCallback，{@code @FlexibleBody Map}，**required 默认 true**）。
 *
 * <p>证据：服务读 **accepted 与 template_id 两键**：
 * <ul>
 *   <li>accepted 缺失（null）→ **以 template_id 是否非空白推断**；否则按宽松布尔
 *       （Boolean 原值；"1" 或忽略大小写 "true" → true；其余 false）</li>
 *   <li>accepted 判定为 true 但 template_id 空白 → BadRequestException「缺少订阅消息模板ID」</li>
 * </ul>
 *
 * <p>accepted=true 时**同时把 enabled 置 true**（前端「仅订阅、不可取消」语义，无需再 PUT /reminder）；
 * accepted=false 时 enabled 置 false 且清空 next_push_time。
 */
@Schema(
		name = "PromotionsFrontSignInSubscribeCallbackBody",
		description = "订阅回写请求体（2 键；@FlexibleBody 支持 JSON / form / multipart）")
public class PromotionsFrontSignInSubscribeCallbackBodyDoc {

	@Schema(
			description =
					"是否接受订阅（可选）。**缺失时以 template_id 非空白推断为 true**；"
							+ "给出时按宽松布尔：Boolean 原值；字符串 \"1\" 或忽略大小写 \"true\" → true；其余 → false。"
							+ "判定为 true 时 template_id 必须非空白，否则嵌入 422「缺少订阅消息模板ID」",
			example = "true")
	public Object accepted;

	@Schema(
			description =
					"订阅消息模板 ID（trim 后使用）。accepted 判定为 true 时**必填**；"
							+ "accepted 缺失时本键非空白即视为接受订阅",
			example = "tmpl_abc123")
	public Object template_id;
}