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


package cn.shopex.ecshopx.systemlink.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；OMS 通信日志 data（恒 2 键）。查询 oms_queue_log WHERE company_id（JWT）ORDER BY created DESC；
 * pageSize>0 分页（不再重复 count），≤0 返回全部满足条件行。
 */
@Schema(name = "SystemLinkOmsQueueLogData")
public class SystemLinkOmsQueueLogDataDoc {

	@Schema(description = "总数（selectCount）", example = "1")
	public Long total_count;

	@Schema(description = "行数组（每行恒 13 键）")
	public java.util.List<SystemLinkOmsQueueLogRowDoc> list;
}
