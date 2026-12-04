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
 * 仅 OpenAPI 文档；获取资源位详细信息成功信封（标准 ApiResult，ResourceLevelGetService.getResourceLevel）。
 * data 双形态：命中且有关联 → 12 键行；**id 空白/非数字、主行查无、或 rel_service 无行 → 空数组 []（均不报错）**。
 * 只读（@Transactional(readOnly=true)）+ 操作员日志（失败忽略）。@Activated(routeAlias="resource.level.get")。
 */
@Schema(name = "ResourceLevelGetSuccessEnvelope")
public class ResourceLevelGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "命中且有关联 → 12 键行；否则空数组 []",
			oneOf = {ResourceLevelGetRowDoc.class, java.util.List.class})
	public Object data;
}
