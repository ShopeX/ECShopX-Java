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
 * 仅 OpenAPI 文档；修改资源状态成功信封（标准 ApiResult，ResourceLevelSetStatusService.updateResourceLevelStatus）。
 * data 双形态：命中 → 更新后重查 11 键行；**resourceLevelId 缺失/空白/非数字、查无、更新后重查消失 → 空数组 []（均不报错）**。
 * 副作用（@Transactional）：UPDATE status（仅 status 列，不写 updated）+ 操作员日志（失败忽略）。
 * @Activated(routeAlias="resource.level.set.status")。
 */
@Schema(name = "ResourceLevelSetStatusSuccessEnvelope")
public class ResourceLevelSetStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "命中 → 11 键更新行；id 无效/查无 → 空数组 []",
			oneOf = {ResourceLevelSetStatusRowDoc.class, java.util.List.class})
	public Object data;
}
