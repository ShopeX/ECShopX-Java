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
 * 仅 OpenAPI 文档；更新资源位成功信封（标准 ApiResult，ResourceLevelUpdateService.updateResourceLevel）。
 * data 恒 1 键 status（Boolean）：true=已更新；**false=id 缺失/空白或 id+company 查无（不报错）**。
 * 副作用（@Transactional）：UPDATE resource_level（WHERE id+company+shop_id 字符串精确；status 强制 active、updated=now；
 * **0 行也返回 true**）+ DELETE 全部 rel_service（不带 shop 条件）+ 按 materialIds 重建 INSERT + 操作员日志（失败忽略）。
 * @Activated(routeAlias="resource.level.update")。
 */
@Schema(name = "ResourceLevelUpdateSuccessEnvelope")
public class ResourceLevelUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ResourceLevelUpdateDataDoc data;

	@Schema(name = "ResourceLevelUpdateData")
	public static class ResourceLevelUpdateDataDoc {

		@Schema(description = "true=已更新；false=id 无效/查无（不报错）", example = "true")
		public Boolean status;
	}
}
