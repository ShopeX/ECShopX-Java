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


package cn.shopex.ecshopx.shuyun.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；等级同步行级校验失败元素。**两种形态**：
 * 行非对象 → 恒 3 键 {index,reason,message}；字段非法 → 6 键（另 gradeId/name/id 原始文本，可 null）。
 */
@Schema(name = "ShuyunLoyaltyGradeSyncFailureRow")
public class ShuyunLoyaltyGradeSyncFailureRowDoc {

	@Schema(description = "grades 数组内下标（0 起）", example = "0")
	public Integer index;

	@Schema(description = "失败原因，固定 invalid_grade_row", example = "invalid_grade_row")
	public String reason;

	@Schema(description = "说明：grade row is not object（行非对象）/ gradeId/name/id invalid（字段非法）",
			example = "gradeId/name/id invalid")
	public String message;

	@Schema(description = "原始 gradeId 文本（**条件键**：字段非法形态才有；可 null）", example = "0")
	public String gradeId;

	@Schema(description = "原始 name 文本（条件键同上）", example = "")
	public String name;

	@Schema(description = "原始 id 文本（条件键同上）", example = "-1")
	public String id;
}
