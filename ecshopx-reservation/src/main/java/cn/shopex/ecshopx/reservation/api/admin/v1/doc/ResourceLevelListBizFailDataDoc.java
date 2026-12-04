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
 * 仅 OpenAPI 文档；获取资源位列表参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "ResourceLevelListBizFailData")
public class ResourceLevelListBizFailDataDoc {

	@Schema(description = "错误文案（硬编码，块间全角「，」连接且**末尾带「，」**）：page 字段是必须的 / page 必须至少为 1 / page 必须是一个整数 /"
			+ " pageSize 字段是必须的 / pageSize 必须至少为 1 / pageSize 不能大于 50 / pageSize 必须是一个整数",
			example = "page 字段是必须的，pageSize 字段是必须的，")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
