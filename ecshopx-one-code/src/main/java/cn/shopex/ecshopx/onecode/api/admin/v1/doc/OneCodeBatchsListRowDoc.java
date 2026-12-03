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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；物品批次行（恒 10 键）。
 * 证据：{@code BatchsRowMapSupport.toBatchRowMap}（:28-43，类型来自 {@code Batchs} 域，表 onecode_batchs）。
 * trace_info 为 json_array 列（JacksonTypeHandler）；**DB null 时输出 []**（与创建/更新响应一致）。
 * 列表查询：company_id 过滤 + thing_id 条件（键缺省 → IS NULL；空白/非数字 → =0；数字 → =值）；created DESC。
 */
@Schema(name = "OneCodeBatchsListRow")
public class OneCodeBatchsListRowDoc {

	@Schema(description = "批次 ID", example = "1")
	public Long batch_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "物品 ID（nullable；列表 thing_id 键缺省时过滤 IS NULL）", example = "1")
	public Long thing_id;

	@Schema(description = "批次编号", example = "B20231101001")
	public String batch_number;

	@Schema(description = "批次名称", example = "示例批次")
	public String batch_name;

	@Schema(description = "批次件数（Integer）", example = "100")
	public Integer batch_quantity;

	@Schema(description = "前台是否可查看流通信息（Boolean；缺省 true）", example = "true")
	public Boolean show_trace;

	@Schema(description = "流通信息（json_array；DB null → []）", example = "[]")
	public Object trace_info;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；nullable）", example = "1700000000")
	public Integer updated;
}