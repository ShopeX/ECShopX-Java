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
 * 仅 OpenAPI 文档；删除资源位成功信封（标准 ApiResult，ResourceLevelDeleteService.deleteResourceLevel）。
 * data 恒 1 键 status（Boolean）：**true=已删除；false=未删除**（resource_level_id 缺失/空白/非数字，或 id+company 查无——均不报错）。
 * 删除前校验：同资源位排班存在 → 422「该资源位已有排班，不可删除」；预约记录存在 → 422「该资源位已有预约记录，不可删除」。
 * 副作用（@Transactional）：DELETE resource_level（+shop_id 条件）+ DELETE resource_level_rel_service（**不带 shop 条件**）+ 操作员日志（失败忽略）。
 * @Activated(routeAlias="resource.level.delete")。
 */
@Schema(name = "ResourceLevelDeleteSuccessEnvelope")
public class ResourceLevelDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ResourceLevelDeleteDataDoc data;

	@Schema(name = "ResourceLevelDeleteData")
	public static class ResourceLevelDeleteDataDoc {

		@Schema(description = "true=已删除；false=id 无效/查无（不报错）", example = "true")
		public Boolean status;
	}
}
