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
 * 仅 OpenAPI 文档；核销记录列表 data（恒 2 键）。**查询仅按 company_id，不含 verified 过滤**（实现如此）。
 */
@Schema(name = "SelfserviceRegistrationVerifyLogData")
public class SelfserviceRegistrationVerifyLogDataDoc {

	@Schema(description = "当前公司报名记录总数（selectCount）", example = "1")
	public Long total_count;

	@Schema(description = "行数组（record_id 倒序；**pageSize≤0（含缺省 0）时不分页返回全部**）")
	public java.util.List<SelfserviceRegistrationVerifyLogRowDoc> list;
}
