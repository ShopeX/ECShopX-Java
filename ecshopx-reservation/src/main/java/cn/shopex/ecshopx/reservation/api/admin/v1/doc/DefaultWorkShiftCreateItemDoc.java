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
 * 仅 OpenAPI 文档；defaultData 数组元素。name 为星期键（消费侧 monday..sunday；无白名单校验，任意非空字符串可存）；
 * value 标量（-1 或可 parse Long），Map/List → 422。
 */
@Schema(name = "DefaultWorkShiftCreateItem")
public class DefaultWorkShiftCreateItemDoc {

	@Schema(description = "星期键（**必填非空**（trim）；消费侧按 monday..sunday 匹配；无白名单校验）",
			example = "monday", requiredMode = Schema.RequiredMode.REQUIRED)
	public String name;

	@Schema(description = "班次类型 ID（**必填标量**；-1=休息（跳过营业窗校验）；其他须可 parse Long 否则 422「排班数据项 value 格式无效」；"
			+ "Map/List/null/空白 → 422；类型查无按休息时段但保留原值）",
			example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object value;
}
