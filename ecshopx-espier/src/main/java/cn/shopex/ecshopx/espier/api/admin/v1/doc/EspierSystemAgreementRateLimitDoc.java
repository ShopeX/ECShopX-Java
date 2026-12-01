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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取安装协议专属限流响应（**真实 HTTP 429**，扁平 body，无 data 嵌套）。
 * 证据：{@code EspierAgreementRateLimitInterceptor}（仅挂 /api/v1/espier/system/agreement）：
 * 按 IP（X-Forwarded-For 首段，缺失用 remoteAddr）Redis INCR 键 espier:agreement:throttle:&lt;ip&gt;，
 * 首次计数设 1 分钟过期；计数 &gt;30 → 直接写 429 + 固定 body {"message":"Too Many Attempts.","status_code":429}。
 */
@Schema(
		name = "EspierSystemAgreementRateLimit",
		description = "IP 限流（真实 HTTP 429，扁平 body；同一 IP 1 分钟内超过 30 次）")
public class EspierSystemAgreementRateLimitDoc {

	@Schema(description = "固定文案", example = "Too Many Attempts.")
	public String message;

	@Schema(description = "固定 429（与真实 HTTP 状态一致）", example = "429")
	public Integer status_code;
}