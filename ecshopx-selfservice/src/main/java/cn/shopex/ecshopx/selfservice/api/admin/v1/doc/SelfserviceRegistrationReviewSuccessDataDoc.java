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
 * 仅 OpenAPI 文档；报名审核成功 data（**恒 1 键 status，值为审核后重新查询的记录行（toApiRow 恒 24 键，非布尔）**；
 * content 原始字符串、record_no 原始数值）。
 */
@Schema(name = "SelfserviceRegistrationReviewSuccessData")
public class SelfserviceRegistrationReviewSuccessDataDoc {

	@Schema(description = "审核后记录行（恒 24 键；status 字段为 passed/rejected）")
	public SelfserviceRegistrationRecordUpdateResultDoc status;
}
