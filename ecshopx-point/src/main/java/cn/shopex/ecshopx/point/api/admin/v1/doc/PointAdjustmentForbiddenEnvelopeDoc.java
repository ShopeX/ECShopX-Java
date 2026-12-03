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

package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；积分调整非 admin 会话失败信封（HTTP 仍 200）：
 * operator_type≠admin → ForbiddenException「请使用超级管理员调整积分」，
 * GlobalExceptionHandler.handleForbidden 检测到类级 @DingoResponse → dingoStyleError(msg,403)
 * → {@code {"data":{message,status_code:403}}}（**HTTP 200 嵌入 403，非真实 403**）。
 */
@Schema(
		name = "PointAdjustmentForbiddenEnvelope",
		description = "非 admin 会话（HTTP 200，data.status_code=403）")
public class PointAdjustmentForbiddenEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointAdjustmentForbiddenDataDoc data;

	@Schema(name = "PointAdjustmentForbiddenData")
	public static class PointAdjustmentForbiddenDataDoc {

		@Schema(description = "错误文案，固定「请使用超级管理员调整积分」", example = "请使用超级管理员调整积分")
		public String message;

		@Schema(description = "嵌入状态码，固定 403（HTTP 仍为 200）", example = "403")
		public Integer status_code;
	}
}