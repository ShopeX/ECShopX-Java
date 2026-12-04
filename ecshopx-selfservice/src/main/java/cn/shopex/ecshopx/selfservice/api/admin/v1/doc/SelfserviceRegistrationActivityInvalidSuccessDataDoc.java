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
 * 仅 OpenAPI 文档；过期报名活动成功 data（恒 1 键）。status 为 UPDATE 影响行数（**整数，非布尔**）：
 * 已执行作废 → 1；重复作废（end_time 已是同秒值）MySQL 默认返回 0 → status=0（仍成功）。
 */
@Schema(name = "SelfserviceRegistrationActivityInvalidSuccessData")
public class SelfserviceRegistrationActivityInvalidSuccessDataDoc {

	@Schema(description = "UPDATE 影响行数（作废成功 1；同值重复更新 0）", example = "1")
	public Integer status;
}
