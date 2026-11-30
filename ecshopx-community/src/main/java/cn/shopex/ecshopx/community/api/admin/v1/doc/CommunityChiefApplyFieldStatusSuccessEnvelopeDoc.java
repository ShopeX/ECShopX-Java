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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；配置字段开关/删除成功信封，对应运行时
 * {@code ApiResult.ok(Map.of("status", true))}（id 非法/查无也幂等返回 true）。
 */
@Schema(name = "CommunityChiefApplyFieldStatusSuccessEnvelope")
public class CommunityChiefApplyFieldStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（单键 status）")
	public CommunityChiefApplyFieldStatusDataDoc data;

	@Schema(name = "CommunityChiefApplyFieldStatusData")
	public static class CommunityChiefApplyFieldStatusDataDoc {

		@Schema(description = "恒为 true（id ≤0/查无幂等成功；默认项删除等业务失败走异常信封）", example = "true")
		public Boolean status;
	}
}