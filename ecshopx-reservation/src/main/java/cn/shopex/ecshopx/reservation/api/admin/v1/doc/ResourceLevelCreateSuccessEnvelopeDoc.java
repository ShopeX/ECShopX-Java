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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增资源位成功信封（标准 ApiResult，ResourceLevelCreateService.createResourceLevel）。
 * data 恒 1 键 status（Boolean true）。status 列强制 active、created=now、updated=null。
 * 副作用（@Transactional）：INSERT resource_level（ID 未回填 → IllegalStateException 真实 500）+ 按 materialIds INSERT rel_service
 * （shop_id=parseLong(shopId)）+ 操作员日志（失败忽略）。@Activated(routeAlias="resource.level.add")。
 */
@Schema(name = "ResourceLevelCreateSuccessEnvelope")
public class ResourceLevelCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ResourceLevelCreateDataDoc data;

	@Schema(name = "ResourceLevelCreateData")
	public static class ResourceLevelCreateDataDoc {

		@Schema(description = "新增成功，恒 true", example = "true")
		public Boolean status;
	}
}
