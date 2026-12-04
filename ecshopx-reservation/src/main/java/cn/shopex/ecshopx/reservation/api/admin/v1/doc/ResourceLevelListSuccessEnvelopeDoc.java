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
 * 仅 OpenAPI 文档；获取资源位列表成功信封（标准 ApiResult，ResourceLevelListService.listResourceLevels）。
 * data 恒 2 键 total_count（COUNT 全量）+ list（12 键行数组）。**page/pageSize 仅校验不参与查询——固定第 1 页 100 条**，
 * resource_level_id DESC；不过滤 status。shopId 空白 → 全部门店。只读 + 操作员日志（失败忽略）。
 * @Activated(routeAlias="resource.level.list")。
 */
@Schema(name = "ResourceLevelListSuccessEnvelope")
public class ResourceLevelListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public ResourceLevelListDataDoc data;

	@Schema(name = "ResourceLevelListData")
	public static class ResourceLevelListDataDoc {

		@Schema(description = "总条数（COUNT 全量，可 >100）", example = "2")
		public Long total_count;

		@Schema(description = "行数组（12 键；**固定前 100 条**，id DESC）")
		public java.util.List<ResourceLevelListRowDoc> list;
	}
}
