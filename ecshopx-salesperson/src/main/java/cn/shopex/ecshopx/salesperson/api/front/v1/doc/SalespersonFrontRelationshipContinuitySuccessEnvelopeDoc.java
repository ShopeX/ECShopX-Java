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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；关系延续埋点成功信封（**标准 ApiResult**，salesperson front
 * SalespersonTaskController.relationshipContinuity → SalespersonRelationshipContinuityService）。
 *
 * <p>证据：服务恒返回 {@code Map.of("status", Boolean.TRUE)} →
 * **data 恒 1 键 status=true（布尔）**，**与 Job 是否真正执行无关**（仅表示已派发）。
 *
 * <p>**副作用**：派发关系延续 Job（payload = 全部入参 + company_id）；
 * **local profile 为同步执行，其余为 Redis 异步 slow 队列**。本请求内不写业务库。
 */
@Schema(
		name = "SalespersonFrontRelationshipContinuitySuccessEnvelope",
		description = "关系延续埋点成功信封（标准 ApiResult；data 恒 status=true，仅表示已派发）")
public class SalespersonFrontRelationshipContinuitySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public SalespersonFrontRelationshipContinuityDataDoc data;

	@Schema(name = "SalespersonFrontRelationshipContinuityData")
	public static class SalespersonFrontRelationshipContinuityDataDoc {

		@Schema(description = "恒布尔 true（**仅表示 Job 已派发，不代表业务处理结果**）", example = "true")
		public Boolean status;
	}
}