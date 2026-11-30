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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；监控页面关联来源请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SourcesMonitorsController.relSources} +
 * {@code DatacubeAdminFlexibleInputMerge.merge}（**Content-Type 依赖**：application/json →
 * query 首个非空白值并入 + body 覆盖；其他 Content-Type → 仅 body）。
 * monitor_id 必填（Number ≥1 或 String；缺失 → 422 缺少必填字段；Number <1 → 422 monitor_id 须大于 0）；
 * sourceIds 必填数组（缺失 → 422 缺少必填字段；非数组 → 真实 400 参数格式错误: source_ids 须为数组；空数组 → 422 sourceIds 不能为空）。
 */
@Schema(
		name = "DatacubeMonitorsRelSourcesBody",
		description = "监控页面关联来源请求体（application/json 时 query 与 body 双通道，其他 Content-Type 仅 body）")
public class DatacubeMonitorsRelSourcesBodyDoc {

	@Schema(
			description = "监控 id（**必填**；Number ≥1 或 String；缺失 → 422 缺少必填字段 monitor_id；Number <1 → 422 monitor_id 须大于 0）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object monitor_id;

	@Schema(
			description = "来源 id 数组（**必填**；非数组 → 真实 400 参数格式错误: source_ids 须为数组；空数组 → 422 sourceIds 不能为空；全量替换）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[1,2]")
	public List<Object> sourceIds;
}