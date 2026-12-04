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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；记录日期行（恒 2 键）。record_date 为 **yyyyMMdd 整数**（如 20261204）；
 * record_date_str 为 yyyy-MM-dd 文本（非法日期 → 422「record_date 数据异常」）。
 */
@Schema(name = "SelfservicePhysicalDateListRow")
public class SelfservicePhysicalDateListRowDoc {

	@Schema(description = "记录日期（**yyyyMMdd 整数**）", example = "20261204")
	public Integer record_date;

	@Schema(description = "日期文本（yyyy-MM-dd）", example = "2026-12-04")
	public String record_date_str;
}
