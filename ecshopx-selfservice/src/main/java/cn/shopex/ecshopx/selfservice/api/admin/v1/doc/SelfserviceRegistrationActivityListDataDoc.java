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
 * 仅 OpenAPI 文档；报名活动列表 data（恒 2 键）。distributor_id>0 且 rel_shop 无命中 → total_count=0、list=[]。
 */
@Schema(name = "SelfserviceRegistrationActivityListData")
public class SelfserviceRegistrationActivityListDataDoc {

	@Schema(description = "满足条件总数（selectCount，不受分页影响；超 Integer.MAX_VALUE 钳位）", example = "1")
	public Integer total_count;

	@Schema(description = "当前页行数组（activity_id 倒序；每行 36 恒有键 + 条件键 total_join_num）")
	public java.util.List<SelfserviceRegistrationActivityListRowDoc> list;
}
